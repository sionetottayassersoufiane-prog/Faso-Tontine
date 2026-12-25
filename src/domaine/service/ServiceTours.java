package domaine.service;

import domaine.modele.*;
import domaine.port.Tirage;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;

public class ServiceTours {
    private final Depots d;
    private final Tirage tirage;
    private final ServiceNotifications notifications;

    public ServiceTours(Depots d, Tirage tirage, ServiceNotifications notifications) {
        this.d = d;
        this.tirage = tirage;
        this.notifications = notifications;
    }

    public void tirerAuSort(long tontineId, long acteurId) {
        fixer(tontineId, acteurId, "Tirage au sort", () -> tirage.melanger(actifs(tontineId)));
    }

    public void ordonner(long tontineId, long acteurId, List<Long> ordre) {
        fixer(tontineId, acteurId, "Ordre choisi par la présidence", () -> {
            List<Long> attendus = actifs(tontineId);
            if (ordre.size() != attendus.size() || !new HashSet<>(ordre).equals(new HashSet<>(attendus))) {
                throw new RegleViolee("RG07", "Chaque membre actif doit apparaître exactement une fois.");
            }
            return ordre;
        });
    }

    public List<LigneCalendrier> calendrier(long tontineId, long acteurId) {
        Gardien.acteur(d, tontineId, acteurId);
        Tontine t = Gardien.tontine(d, tontineId);
        List<Operation> valides = Ecritures.valides(d.operations().deLaTontine(tontineId));
        return d.tours().deLaTontine(tontineId).stream()
                .map(tour -> new LigneCalendrier(tour.periode(), t.echeance(tour.periode()),
                        Gardien.membreDe(d, tontineId, tour.beneficiaireId()).masque(),
                        valides.stream().anyMatch(o -> o.type() == TypeOperation.VERSEMENT
                                && o.periode() == tour.periode())))
                .toList();
    }

    public List<TraceOrdre> historiqueOrdre(long tontineId, long acteurId) {
        Gardien.acteur(d, tontineId, acteurId);
        return d.journalOrdre().deLaTontine(tontineId);
    }

    public Operation verser(long tontineId, long acteurId, int periode) {
        return d.transaction().executer(() -> {
            d.tontines().verrouiller(tontineId);
            Gardien.bureau(d, tontineId, acteurId);
            Tontine t = Gardien.tontine(d, tontineId);
            Tour tour = d.tours().deLaTontine(tontineId).stream()
                    .filter(x -> x.periode() == periode).findFirst()
                    .orElseThrow(() -> new RegleViolee("F3", "Aucun bénéficiaire pour cette période."));
            List<Operation> valides = Ecritures.valides(d.operations().deLaTontine(tontineId));
            if (valides.stream().anyMatch(o -> o.type() == TypeOperation.VERSEMENT && o.periode() == periode)) {
                throw new RegleViolee("RG07", "La cagnotte de cette période est déjà versée.");
            }
            List<Long> membres = actifs(tontineId);
            boolean toutRegle = membres.stream().allMatch(id ->
                    Ecritures.chercher(valides, id, periode, TypeOperation.COTISATION).isPresent());
            if (!toutRegle) {
                throw new RegleViolee("RG08", "Versement bloqué : toutes les cotisations ne sont pas réglées.");
            }
            long cagnotte = Math.multiplyExact(t.montant(), membres.size());
            Operation versement = d.operations().ajouter(new Operation(0, tontineId, tour.beneficiaireId(),
                    periode, TypeOperation.VERSEMENT, cagnotte, d.horloge().maintenant(), acteurId, null, "", null));
            notifications.annoncerBeneficiaire(t, periode, Gardien.membreDe(d, tontineId, tour.beneficiaireId()),
                    cagnotte, versement.id());
            return versement;
        });
    }

    private void fixer(long tontineId, long acteurId, String mode,
                       java.util.function.Supplier<List<Long>> ordre) {
        d.transaction().lancer(() -> {
            d.tontines().verrouiller(tontineId);
            Gardien.presidente(d, tontineId, acteurId);
            if (Gardien.cycleCommence(d, Gardien.tontine(d, tontineId))) {
                throw new RegleViolee("RG09", "L'ordre des tours ne change plus après le début du cycle.");
            }
            List<Long> ids = ordre.get();
            if (ids.size() < 2) {
                throw new RegleViolee("F3", "Il faut au moins deux membres actifs.");
            }
            List<Tour> tours = new ArrayList<>();
            for (int i = 0; i < ids.size(); i++) {
                tours.add(new Tour(tontineId, i + 1, ids.get(i)));
            }
            d.tours().remplacer(tontineId, tours);
            String noms = ids.stream().map(id -> Gardien.membreDe(d, tontineId, id).nom())
                    .collect(java.util.stream.Collectors.joining(", "));
            d.journalOrdre().ajouter(new TraceOrdre(tontineId, acteurId, d.horloge().maintenant(),
                    mode + " : " + noms));
        });
    }

    private List<Long> actifs(long tontineId) {
        return d.membres().deLaTontine(tontineId).stream().filter(Membre::actif).map(Membre::id).toList();
    }
}
