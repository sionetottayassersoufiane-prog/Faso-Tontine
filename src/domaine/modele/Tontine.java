package domaine.modele;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

public record Tontine(long id, String nom, long montant, Periodicite periodicite, int maxMembres, LocalDate dateDebut) {
    public static final LocalTime HEURE_ECHEANCE = LocalTime.NOON;

    public Tontine {
        if (nom == null || nom.isBlank() || nom.length() > 60) {
            throw new RegleViolee("F1", "Le nom de la tontine est obligatoire (60 caractères au plus).");
        }
        if (montant <= 0 || montant > 100_000_000) {
            throw new RegleViolee("RG03", "La cotisation doit être un montant entre 1 et 100 000 000 FCFA.");
        }
        if (maxMembres < 2 || maxMembres > 100) {
            throw new RegleViolee("F1", "Le nombre de membres doit être compris entre 2 et 100.");
        }
        if (periodicite == null || dateDebut == null) {
            throw new RegleViolee("F1", "La périodicité et la date de début sont obligatoires.");
        }
    }

    public LocalDateTime echeance(int periode) {
        LocalDate jour = periodicite == Periodicite.HEBDOMADAIRE
                ? dateDebut.plusWeeks(periode - 1L)
                : dateDebut.plusMonths(periode - 1L);
        return jour.atTime(HEURE_ECHEANCE);
    }

    public LocalDateTime limiteSansPenalite(int periode) {
        return echeance(periode).plusHours(48);
    }

    public long penalite() {
        return montant / 10;
    }
}
