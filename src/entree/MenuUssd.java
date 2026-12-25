package entree;

import domaine.modele.*;
import domaine.port.Horloge;
import domaine.service.*;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class MenuUssd {
    public static final String CODE = "*144*88#";
    public static final int LONGUEUR_MAX = 182;
    private static final Duration INACTIVITE = Duration.ofSeconds(60);
    private static final DateTimeFormatter JOUR = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    public record Reponse(String texte, boolean fin) {
    }

    private enum Etape {
        PIN, TONTINE, MENU, OPERATEUR, CODE_RECU
    }

    private static final class Session {
        private final String telephone;
        private Etape etape = Etape.PIN;
        private LocalDateTime activite;
        private List<Membre> adhesions = List.of();
        private Membre membre;
        private int periode;

        private Session(String telephone, LocalDateTime activite) {
            this.telephone = telephone;
            this.activite = activite;
        }
    }

    private final Map<String, Session> sessions = new ConcurrentHashMap<>();
    private final ServiceAuthentification auth;
    private final ServiceTontines tontines;
    private final ServiceTours tours;
    private final ServiceCotisations cotisations;
    private final Horloge horloge;
    private final ServiceRecus recus;

    public MenuUssd(ServiceAuthentification auth, ServiceTontines tontines, ServiceTours tours,
                    ServiceCotisations cotisations, Horloge horloge,
                    ServiceRecus recus) {
        this.auth = auth;
        this.tontines = tontines;
        this.tours = tours;
        this.cotisations = cotisations;
        this.horloge = horloge;
        this.recus = recus;
    }

    public Reponse traiter(String sessionId, String telephone, String saisie) {
        LocalDateTime maintenant = horloge.maintenant();
        String entree = saisie == null ? "" : saisie.trim();
        if (entree.equals(CODE)) {
            sessions.values().removeIf(s -> Duration.between(s.activite, maintenant).compareTo(INACTIVITE) > 0);
            sessions.put(sessionId, new Session(telephone, maintenant));
            return suite("FasoTontine\nEntrez votre code PIN :");
        }
        Session s = sessions.get(sessionId);
        if (s == null || !s.telephone.equals(telephone)
                || Duration.between(s.activite, maintenant).compareTo(INACTIVITE) > 0) {
            sessions.remove(sessionId);
            return new Reponse("Session expirée. Composez " + CODE, true);
        }
        s.activite = maintenant;
        Reponse reponse;
        try {
            reponse = avancer(s, entree);
        } catch (RegleViolee e) {
            reponse = fin(e.getMessage());
        }
        if (reponse.fin()) {
            sessions.remove(sessionId);
        }
        return reponse;
    }

    private Reponse avancer(Session s, String entree) {
        return switch (s.etape) {
            case PIN -> identifier(s, entree);
            case TONTINE -> choisirTontine(s, entree);
            case MENU -> menu(s, entree);
            case OPERATEUR -> payer(s, entree);
            case CODE_RECU -> verifier(s, entree);
        };
    }

    private Reponse identifier(Session s, String pin) {
        auth.connecter(s.telephone, pin);
        s.adhesions = tontines.adhesions(s.telephone);
        if (s.adhesions.isEmpty()) {
            return fin("Aucune tontine pour ce numéro.");
        }
        if (s.adhesions.size() == 1) {
            return ouvrirMenu(s, s.adhesions.get(0));
        }
        StringBuilder texte = new StringBuilder("Choisissez :");
        for (int i = 0; i < Math.min(s.adhesions.size(), 7); i++) {
            Membre m = s.adhesions.get(i);
            String nom = tontines.tontine(m.tontineId(), m.id()).nom();
            texte.append('\n').append(i + 1).append(". ").append(nom, 0, Math.min(nom.length(), 18));
        }
        s.etape = Etape.TONTINE;
        return suite(texte.toString());
    }

    private Reponse choisirTontine(Session s, String entree) {
        if (!entree.matches("[1-7]") || Integer.parseInt(entree) > s.adhesions.size()) {
            return fin("Choix invalide.");
        }
        return ouvrirMenu(s, s.adhesions.get(Integer.parseInt(entree) - 1));
    }

    private Reponse ouvrirMenu(Session s, Membre membre) {
        s.membre = membre;
        s.etape = Etape.MENU;
        String nom = tontines.tontine(membre.tontineId(), membre.id()).nom();
        return suite(nom.substring(0, Math.min(nom.length(), 30))
                + "\n1. Mon solde\n2. Prochaine échéance\n3. Prochain bénéficiaire\n4. Payer ma cotisation"
                + "\n5. Mon dernier reçu" + (membre.role() == Role.PRESIDENTE ? "\n6. Vérifier un reçu" : ""));
    }

    private Reponse menu(Session s, String entree) {
        long tontineId = s.membre.tontineId();
        Tontine t = tontines.tontine(tontineId, s.membre.id());
        return switch (entree) {
            case "1" -> {
                Solde solde = cotisations.solde(tontineId, s.membre.id());
                yield fin("Cotisé : " + solde.cotise() + " FCFA\nPénalités dues : " + solde.penalitesDues()
                        + " FCFA\nReçu : " + solde.recu() + " FCFA");
            }
            case "2" -> {
                var periode = cotisations.prochainePeriodeImpayee(tontineId, s.membre.id());
                yield periode.isEmpty() ? fin("Aucune cotisation à payer.")
                        : fin("Période " + periode.getAsInt() + " : " + t.montant() + " FCFA avant le "
                        + t.echeance(periode.getAsInt()).format(JOUR) + " à 12h.");
            }
            case "3" -> tours.calendrier(tontineId, s.membre.id()).stream()
                    .filter(l -> !l.versee())
                    .findFirst()
                    .map(l -> fin("Prochain bénéficiaire : " + l.beneficiaire().nom() + " (période "
                            + l.periode() + ")"))
                    .orElseGet(() -> fin("Aucun bénéficiaire à venir."));
            case "4" -> {
                var periode = cotisations.prochainePeriodeImpayee(tontineId, s.membre.id());
                if (periode.isEmpty()) {
                    yield fin("Aucune cotisation à payer.");
                }
                s.periode = periode.getAsInt();
                s.etape = Etape.OPERATEUR;
                yield suite("Payer " + t.montant() + " FCFA pour la période " + s.periode
                        + " ?\n1. Orange Money\n2. Moov Money\n0. Annuler");
            }
            case "5" -> recus.mesRecus(tontineId, s.membre.id()).stream()
                    .max(Comparator.comparingLong(c -> c.recu().id()))
                    .map(c -> fin("Reçu " + c.recu().numero() + "\n" + c.recu().montant() + " FCFA, période "
                            + c.recu().periode() + "\n" + c.etat() + "\nCode " + c.recu().code()))
                    .orElseGet(() -> fin("Aucun reçu pour l'instant."));
            case "6" -> {
                if (s.membre.role() != Role.PRESIDENTE) {
                    yield fin("Choix invalide.");
                }
                s.etape = Etape.CODE_RECU;
                yield suite("Entrez le code du reçu :");
            }
            default -> fin("Choix invalide.");
        };
    }

    private Reponse verifier(Session s, String code) {
        return recus.verifier(s.membre.tontineId(), s.membre.id(), code)
                .map(c -> fin(c.etat() + "\n" + c.recu().numero() + "\n" + c.recu().membre() + "\n"
                        + c.recu().montant() + " FCFA, période " + c.recu().periode()))
                .orElseGet(() -> fin("Reçu introuvable. Ne considérez pas ce paiement comme prouvé."));
    }

    private Reponse payer(Session s, String entree) {
        String operateur = switch (entree) {
            case "1" -> "ORANGE";
            case "2" -> "MOOV";
            default -> null;
        };
        if (operateur == null) {
            return fin("Paiement annulé.");
        }
        Operation paiement = cotisations.payerParMobile(s.membre.tontineId(), s.membre.id(), s.periode, operateur);
        return fin("Demande envoyée. Vous recevrez une confirmation par SMS. Reçu "
                + Recu.numero(paiement.date().getYear(), paiement.id()) + " dans « Mes reçus ».");
    }

    private static Reponse suite(String texte) {
        return new Reponse(couper(texte), false);
    }

    private static Reponse fin(String texte) {
        return new Reponse(couper(texte), true);
    }

    private static String couper(String texte) {
        return texte.length() <= LONGUEUR_MAX ? texte : texte.substring(0, LONGUEUR_MAX - 3) + "...";
    }
}
