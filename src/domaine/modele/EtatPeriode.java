package domaine.modele;

import java.time.LocalDateTime;
import java.util.List;

public record EtatPeriode(int periode, LocalDateTime echeance, List<LigneEtat> lignes, long collecte, long attendu,
                          boolean versee) {
    public boolean complete() {
        return attendu > 0 && collecte == attendu;
    }
}
