package domaine.service;

import domaine.modele.*;

final class Gardien {
    private Gardien() {
    }

    static Tontine tontine(Depots d, long id) {
        return d.tontines().trouver(id)
                .orElseThrow(() -> new RegleViolee("F1", "Tontine introuvable."));
    }

    static Membre membreDe(Depots d, long tontineId, long membreId) {
        return d.membres().trouver(membreId)
                .filter(m -> m.tontineId() == tontineId)
                .orElseThrow(() -> new RegleViolee("F1", "Membre introuvable dans cette tontine."));
    }

    static Membre acteur(Depots d, long tontineId, long acteurId) {
        return d.membres().trouver(acteurId)
                .filter(m -> m.tontineId() == tontineId && m.actif())
                .orElseThrow(() -> new AccesRefuse("F4", "Vous n'êtes pas membre de cette tontine."));
    }

    static Membre bureau(Depots d, long tontineId, long acteurId) {
        Membre m = acteur(d, tontineId, acteurId);
        if (m.role() == Role.MEMBRE) {
            throw new AccesRefuse("RG09", "Action réservée à la présidence et à la trésorerie.");
        }
        return m;
    }

    static Membre presidente(Depots d, long tontineId, long acteurId) {
        Membre m = acteur(d, tontineId, acteurId);
        if (m.role() != Role.PRESIDENTE) {
            throw new AccesRefuse("RG09", "Action réservée à la présidence.");
        }
        return m;
    }

    static boolean cycleCommence(Depots d, Tontine t) {
        return !d.horloge().maintenant().toLocalDate().isBefore(t.dateDebut())
                || !d.operations().deLaTontine(t.id()).isEmpty();
    }
}
