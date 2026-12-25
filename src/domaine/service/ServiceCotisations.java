package domaine.service;

import domaine.modele.*;
import domaine.port.PaiementMobile;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.OptionalInt;

public class ServiceCotisations {
    private static final Map<String, String> MODES =
            Map.of("ESPECES", "Espèces", "ORANGE_MONEY", "Orange Money", "MOOV_MONEY", "Moov Money");

    private final Depots d;
    private final PaiementMobile paiement;
    private final ServiceNotifications notifications;
    private final ServiceRecus recus;

    public ServiceCotisations(Depots d, PaiementMobile paiement, ServiceNotifications notifications,
                              ServiceRecus recus) {
        this.d = d;
        this.recus = recus;
        this.paiement = paiement;
        this.notifications = notifications;
    }

    public Operation enregistrer(long tontineId, long acteurId, long membreId, int periode) {
        return enregistrer(tontineId, acteurId, membreId, periode, "ESPECES", null);
    }

    public Operation enregistrer(long tontineId, long acteurId, long membreId, int periode, String mode,
                                 String reference) {
        String moyen = mode == null || mode.isBlank() ? "ESPECES" : mode;
        if (!MODES.containsKey(moyen)) {
            throw new RegleViolee("F2", "Mode de paiement inconnu.");
        }
        String saisie = reference == null ? "" : reference.trim();
        boolean mobile = !moyen.equals("ESPECES");
        if (mobile && (saisie.isEmpty() || saisie.length() > 50)) {
            throw new RegleViolee("F2", "Référence de transaction obligatoire (50 caractères au plus).");
        }
        return d.transaction().executer(() -> {
            d.tontines().verrouiller(tontineId);
            Gardien.bureau(d, tontineId, acteurId);
            Membre membre = verifierCotisable(tontineId, membreId, periode);
            if (mobile && Ecritures.valides(d.operations().deLaTontine(tontineId)).stream()
                    .anyMatch(o -> saisie.equalsIgnoreCase(o.reference()))) {
                throw new RegleViolee("F2", "Cette référence a déjà servi pour une autre cotisation.");
            }
            return ecrire(Gardien.tontine(d, tontineId), membre, periode, acteurId, MODES.get(moyen),
                    mobile ? saisie : null);
        });
    }

    public Operation payerParMobile(long tontineId, long membreId, int periode, String operateur) {
        return d.transaction().executer(() -> {
            d.tontines().verrouiller(tontineId);
            Gardien.acteur(d, tontineId, membreId);
            Membre membre = verifierCotisable(tontineId, membreId, periode);
            Tontine t = Gardien.tontine(d, tontineId);
            String reference = "T" + tontineId + "-P" + periode + "-" + membre.telephone();
            if (!paiement.debiter(operateur, membre.telephone(), t.montant(), reference)) {
                throw new RegleViolee("F10", "Paiement refusé par l'opérateur : solde insuffisant.");
            }
            return ecrire(t, membre, periode, membreId, MODES.getOrDefault(operateur + "_MONEY", operateur),
                    reference);
        });
    }

    public void reglerPenalite(long tontineId, long acteurId, long membreId, int periode) {
        d.transaction().lancer(() -> {
            d.tontines().verrouiller(tontineId);
            Gardien.bureau(d, tontineId, acteurId);
            List<Operation> valides = Ecritures.valides(d.operations().deLaTontine(tontineId));
            Operation penalite = Ecritures.chercher(valides, membreId, periode, TypeOperation.PENALITE)
                    .orElseThrow(() -> new RegleViolee("RG06", "Aucune pénalité à régler."));
            if (Ecritures.chercher(valides, membreId, periode, TypeOperation.REGLEMENT_PENALITE).isPresent()) {
                throw new RegleViolee("RG06", "Cette pénalité est déjà réglée.");
            }
            recus.emettre(d.operations().ajouter(new Operation(0, tontineId, membreId, periode,
                    TypeOperation.REGLEMENT_PENALITE, penalite.montant(), d.horloge().maintenant(), acteurId, null, "",
                    null)));
        });
    }

    public void corriger(long tontineId, long acteurId, long operationId, String motif) {
        if (motif == null || motif.isBlank() || motif.length() > 200) {
            throw new RegleViolee("RG10", "Indiquez le motif de la correction (200 caractères au plus).");
        }
        d.transaction().lancer(() -> {
            d.tontines().verrouiller(tontineId);
            Gardien.bureau(d, tontineId, acteurId);
            List<Operation> valides = Ecritures.valides(d.operations().deLaTontine(tontineId));
            Operation cible = valides.stream().filter(o -> o.id() == operationId).findFirst()
                    .orElseThrow(() -> new RegleViolee("RG10", "Opération introuvable ou déjà corrigée."));
            boolean versee = valides.stream()
                    .anyMatch(o -> o.type() == TypeOperation.VERSEMENT && o.periode() == cible.periode());
            if (cible.type() == TypeOperation.COTISATION && versee) {
                throw new RegleViolee("RG10", "Corrigez d'abord le versement de cette période.");
            }
            inverser(cible, acteurId, motif);
            if (cible.type() == TypeOperation.PENALITE) {
                Ecritures.chercher(valides, cible.membreId(), cible.periode(), TypeOperation.REGLEMENT_PENALITE)
                        .ifPresent(reglement -> inverser(reglement, acteurId, motif));
            }
            if (cible.type() == TypeOperation.COTISATION) {
                valides.stream()
                        .filter(o -> o.membreId() == cible.membreId() && o.periode() == cible.periode())
                        .filter(o -> o.type() == TypeOperation.PENALITE
                                || o.type() == TypeOperation.REGLEMENT_PENALITE)
                        .forEach(o -> inverser(o, acteurId, motif));
            }
        });
    }

    public EtatPeriode etat(long tontineId, long acteurId, int periode) {
        Membre acteur = Gardien.acteur(d, tontineId, acteurId);
        Tontine t = Gardien.tontine(d, tontineId);
        if (periode < 1 || periode > 999) {
            throw new RegleViolee("F2", "La période doit être comprise entre 1 et 999.");
        }
        List<Operation> valides = Ecritures.valides(d.operations().deLaTontine(tontineId));
        LocalDateTime maintenant = d.horloge().maintenant();
        List<LigneEtat> lignes = new ArrayList<>();
        long collecte = 0;
        for (Membre m : d.membres().deLaTontine(tontineId)) {
            if (!m.actif()) {
                continue;
            }
            var cotisation = Ecritures.chercher(valides, m.id(), periode, TypeOperation.COTISATION);
            long penalite = Ecritures.chercher(valides, m.id(), periode, TypeOperation.PENALITE)
                    .map(Operation::montant).orElse(0L);
            StatutCotisation statut;
            if (cotisation.isPresent()) {
                collecte += cotisation.get().montant();
                statut = penalite > 0 ? StatutCotisation.PAYE_EN_RETARD : StatutCotisation.A_JOUR;
            } else {
                statut = maintenant.isAfter(t.limiteSansPenalite(periode))
                        ? StatutCotisation.EN_RETARD : StatutCotisation.EN_ATTENTE;
            }
            lignes.add(new LigneEtat(acteur.role() != Role.MEMBRE || m.id() == acteur.id() ? m : m.masque(), statut, penalite, cotisation.map(Operation::id).orElse(null)));
        }
        boolean versee = valides.stream()
                .anyMatch(o -> o.type() == TypeOperation.VERSEMENT && o.periode() == periode);
        return new EtatPeriode(periode, t.echeance(periode), lignes, collecte, t.montant() * lignes.size(), versee);
    }

    public int periodeEnCours(long tontineId, long acteurId) {
        Gardien.acteur(d, tontineId, acteurId);
        List<Operation> valides = Ecritures.valides(d.operations().deLaTontine(tontineId));
        return d.tours().deLaTontine(tontineId).stream()
                .mapToInt(Tour::periode)
                .filter(p -> valides.stream()
                        .noneMatch(o -> o.type() == TypeOperation.VERSEMENT && o.periode() == p))
                .findFirst()
                .orElse(1);
    }

    public OptionalInt prochainePeriodeImpayee(long tontineId, long membreId) {
        Gardien.acteur(d, tontineId, membreId);
        List<Operation> valides = Ecritures.valides(d.operations().deLaTontine(tontineId));
        return d.tours().deLaTontine(tontineId).stream()
                .mapToInt(Tour::periode)
                .filter(p -> Ecritures.chercher(valides, membreId, p, TypeOperation.COTISATION).isEmpty())
                .findFirst();
    }

    public Solde solde(long tontineId, long membreId) {
        Gardien.acteur(d, tontineId, membreId);
        List<Operation> miennes = Ecritures.valides(d.operations().deLaTontine(tontineId)).stream()
                .filter(o -> o.membreId() == membreId).toList();
        return new Solde(somme(miennes, TypeOperation.COTISATION),
                somme(miennes, TypeOperation.PENALITE) - somme(miennes, TypeOperation.REGLEMENT_PENALITE),
                somme(miennes, TypeOperation.VERSEMENT));
    }

    public List<Operation> journal(long tontineId, long acteurId) {
        Gardien.bureau(d, tontineId, acteurId);
        return d.operations().deLaTontine(tontineId);
    }

    private static long somme(List<Operation> operations, TypeOperation type) {
        return operations.stream().filter(o -> o.type() == type).mapToLong(Operation::montant).sum();
    }

    private Membre verifierCotisable(long tontineId, long membreId, int periode) {
        Membre membre = Gardien.membreDe(d, tontineId, membreId);
        if (!membre.actif()) {
            throw new RegleViolee("F2", "Ce membre est désactivé.");
        }
        if (d.tours().deLaTontine(tontineId).stream().noneMatch(t -> t.periode() == periode)) {
            throw new RegleViolee("F2", "Période hors calendrier. Générez d'abord l'ordre des tours.");
        }
        List<Operation> valides = Ecritures.valides(d.operations().deLaTontine(tontineId));
        if (valides.stream().anyMatch(o -> o.type() == TypeOperation.VERSEMENT && o.periode() == periode)) {
            throw new RegleViolee("F2", "Ce tour est clôturé : la cagnotte est déjà versée.");
        }
        if (Ecritures.chercher(valides, membreId, periode, TypeOperation.COTISATION).isPresent()) {
            throw new RegleViolee("RG05", "Ce membre a déjà cotisé pour cette période.");
        }
        return membre;
    }

    private Operation ecrire(Tontine t, Membre membre, int periode, long auteurId, String mode,
                             String reference) {
        LocalDateTime maintenant = d.horloge().maintenant();
        Operation cotisation = d.operations().ajouter(new Operation(0, t.id(), membre.id(), periode,
                TypeOperation.COTISATION, t.montant(), maintenant, auteurId, null, mode, reference));
        if (maintenant.isAfter(t.limiteSansPenalite(periode))) {
            d.operations().ajouter(new Operation(0, t.id(), membre.id(), periode, TypeOperation.PENALITE,
                    t.penalite(), maintenant, auteurId, cotisation.id(), "Retard de plus de 48 h", null));
        }
        recus.emettre(cotisation);
        notifications.confirmerPaiement(t, periode, membre, cotisation.id());
        return cotisation;
    }

    private void inverser(Operation cible, long auteurId, String motif) {
        d.operations().ajouter(new Operation(0, cible.tontineId(), cible.membreId(), cible.periode(),
                TypeOperation.CORRECTION, -cible.montant(), d.horloge().maintenant(), auteurId, cible.id(),
                motif.trim(), null));
    }
}
