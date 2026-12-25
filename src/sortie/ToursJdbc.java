package sortie;

import domaine.modele.Tour;
import domaine.port.DepotTours;
import java.util.List;

public class ToursJdbc implements DepotTours {
    private final Base base;

    public ToursJdbc(Base base) {
        this.base = base;
    }

    @Override
    public void remplacer(long tontineId, List<Tour> tours) {
        base.executer(() -> {
            base.modifier("DELETE FROM tours WHERE tontine_id = ?", tontineId);
            tours.forEach(t -> base.modifier(
                    "INSERT INTO tours (tontine_id, periode, beneficiaire_id) VALUES (?, ?, ?)",
                    t.tontineId(), t.periode(), t.beneficiaireId()));
            return null;
        });
    }

    @Override
    public List<Tour> deLaTontine(long tontineId) {
        return base.lister("SELECT * FROM tours WHERE tontine_id = ? ORDER BY periode",
                r -> new Tour(r.getLong("tontine_id"), r.getInt("periode"), r.getLong("beneficiaire_id")),
                tontineId);
    }
}
