package domaine.service;

import domaine.modele.*;
import domaine.port.Notificateur;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class ServiceNotifications {
    public static final int TENTATIVES_MAX = 3;
    private static final int LONGUEUR_SMS = 160;
    private static final DateTimeFormatter JOUR = DateTimeFormatter.ofPattern("dd/MM 'à' HH'h'");

    private final Depots d;
    private final List<Notificateur> canaux;

    public ServiceNotifications(Depots d, List<Notificateur> canaux) {
        this.d = d;
        this.canaux = List.copyOf(canaux);
    }

    public List<String> canauxDisponibles() {
        return canaux.stream().map(Notificateur::canal).toList();
    }

    void confirmerPaiement(Tontine t, int periode, Membre m, long operationId) {
        deposer("CONF:" + operationId, m, TypeMessage.CONFIRMATION,
                t.nom() + " : paiement de " + t.montant() + " FCFA reçu pour la période " + periode + ". Merci.");
    }

    void annoncerBeneficiaire(Tontine t, int periode, Membre beneficiaire, long cagnotte, long operationId) {
        for (Membre m : d.membres().deLaTontine(t.id())) {
            if (m.actif()) {
                deposer("BENEF:" + operationId + ":" + m.id(), m, TypeMessage.BENEFICIAIRE,
                        t.nom() + " : " + beneficiaire.nom() + " reçoit " + cagnotte + " FCFA (période "
                                + periode + ").");
            }
        }
    }

    public int programmerEcheances() {
        return d.transaction().executer(() -> {
            LocalDateTime maintenant = d.horloge().maintenant();
            int ajoutes = 0;
            for (Tontine t : d.tontines().toutes()) {
                List<Operation> valides = Ecritures.valides(d.operations().deLaTontine(t.id()));
                for (Tour tour : d.tours().deLaTontine(t.id())) {
                    int p = tour.periode();
                    LocalDateTime echeance = t.echeance(p);
                    boolean veille = maintenant.toLocalDate().equals(echeance.toLocalDate().minusDays(1));
                    boolean retard = maintenant.isAfter(t.limiteSansPenalite(p));
                    if (!veille && !retard) {
                        continue;
                    }
                    for (Membre m : d.membres().deLaTontine(t.id())) {
                        if (!m.actif()
                                || Ecritures.chercher(valides, m.id(), p, TypeOperation.COTISATION).isPresent()) {
                            continue;
                        }
                        boolean ajoute = veille
                                ? deposer("RAPPEL:" + t.id() + ":" + p + ":" + m.id(), m, TypeMessage.RAPPEL,
                                t.nom() + " : rappel, cotisation de " + t.montant() + " FCFA due le "
                                        + echeance.format(JOUR) + ".")
                                : deposer("RETARD:" + t.id() + ":" + p + ":" + m.id(), m, TypeMessage.RETARD,
                                t.nom() + " : retard période " + p + ". Payez " + t.montant()
                                        + " FCFA + " + t.penalite() + " FCFA de pénalité.");
                        ajoutes += ajoute ? 1 : 0;
                    }
                }
            }
            return ajoutes;
        });
    }

    public int traiterFile() {
        return d.transaction().executer(() -> {
            int envoyes = 0;
            for (Message message : d.messages().reserverEnAttente(100)) {
                Membre m = d.membres().trouver(message.membreId()).orElseThrow();
                List<Notificateur> ordre = ordrePour(m);
                if (ordre.isEmpty()) {
                    d.messages().modifier(message.apresEssai(StatutMessage.ECHEC, ""));
                    continue;
                }
                Notificateur canal = ordre.get(message.tentatives() % ordre.size());
                boolean ok = tenter(canal, m, message.texte());
                StatutMessage statut = ok ? StatutMessage.ENVOYE
                        : message.tentatives() + 1 >= TENTATIVES_MAX ? StatutMessage.ECHEC : StatutMessage.EN_ATTENTE;
                d.messages().modifier(message.apresEssai(statut, canal.canal()));
                envoyes += ok ? 1 : 0;
            }
            return envoyes;
        });
    }

    public int relancer(long tontineId, long acteurId, int periode) {
        return d.transaction().executer(() -> {
            d.tontines().verrouiller(tontineId);
            Gardien.bureau(d, tontineId, acteurId);
            Tontine t = Gardien.tontine(d, tontineId);
            if (d.tours().deLaTontine(tontineId).stream().noneMatch(x -> x.periode() == periode)) {
                throw new RegleViolee("F6", "Cette période n'est pas au calendrier.");
            }
            List<Operation> valides = Ecritures.valides(d.operations().deLaTontine(tontineId));
            LocalDateTime maintenant = d.horloge().maintenant();
            boolean retard = maintenant.isAfter(t.limiteSansPenalite(periode));
            int ajoutes = 0;
            for (Membre m : d.membres().deLaTontine(tontineId)) {
                if (!m.actif()
                        || Ecritures.chercher(valides, m.id(), periode, TypeOperation.COTISATION).isPresent()) {
                    continue;
                }
                String texte = t.nom() + " : relance, cotisation de " + t.montant() + " FCFA pour la période "
                        + periode + (retard ? " en retard." : " attendue le "
                        + t.echeance(periode).format(JOUR) + ".");
                ajoutes += deposer("RELANCE:" + tontineId + ":" + periode + ":" + m.id() + ":"
                        + maintenant.toLocalDate(), m, retard ? TypeMessage.RETARD : TypeMessage.RAPPEL, texte) ? 1 : 0;
            }
            return ajoutes;
        });
    }

    public void renvoyer(long tontineId, long acteurId, long messageId) {
        d.transaction().lancer(() -> {
            d.tontines().verrouiller(tontineId);
            Gardien.bureau(d, tontineId, acteurId);
            Message echec = d.messages().recents(tontineId, 100).stream()
                    .filter(x -> x.id() == messageId && x.statut() == StatutMessage.ECHEC)
                    .findFirst()
                    .orElseThrow(() -> new RegleViolee("F6", "Ce message n'est pas en échec."));
            d.messages().modifier(new Message(echec.id(), echec.cle(), echec.membreId(), echec.type(), echec.texte(),
                    StatutMessage.EN_ATTENTE, 1, echec.canalUtilise(), echec.creeLe()));
        });
    }

    public List<Message> historique(long tontineId, long acteurId) {
        Gardien.bureau(d, tontineId, acteurId);
        return d.messages().recents(tontineId, 100);
    }

    private static boolean tenter(Notificateur canal, Membre m, String texte) {
        try {
            return canal.envoyer(m, texte);
        } catch (RuntimeException panne) {
            return false;
        }
    }

    private List<Notificateur> ordrePour(Membre m) {
        List<Notificateur> ordre = new ArrayList<>(canaux.stream().filter(c -> c.peutJoindre(m)).toList());
        ordre.sort((a, b) -> Boolean.compare(!a.canal().equals(m.canal()), !b.canal().equals(m.canal())));
        return ordre;
    }

    private boolean deposer(String cle, Membre m, TypeMessage type, String texte) {
        String court = texte.length() <= LONGUEUR_SMS ? texte : texte.substring(0, LONGUEUR_SMS - 3) + "...";
        return d.messages().ajouterSiAbsent(new Message(0, cle, m.id(), type, court, StatutMessage.EN_ATTENTE,
                0, "", d.horloge().maintenant()));
    }
}
