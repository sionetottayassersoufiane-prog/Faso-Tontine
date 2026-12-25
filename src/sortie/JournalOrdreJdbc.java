package sortie;

import domaine.modele.TraceOrdre;
import domaine.port.JournalOrdre;
import java.time.LocalDateTime;
import java.util.List;

public class JournalOrdreJdbc implements JournalOrdre {
    private final Base base;

    public JournalOrdreJdbc(Base base) {
        this.base = base;
    }

    @Override
    public void ajouter(TraceOrdre t) {
        base.modifier("INSERT INTO traces_ordre (tontine_id, auteur_id, date_trace, description) VALUES (?, ?, ?, ?)",
                t.tontineId(), t.auteurId(), t.date(), t.description());
    }

    @Override
    public List<TraceOrdre> deLaTontine(long tontineId) {
        return base.lister("SELECT * FROM traces_ordre WHERE tontine_id = ? ORDER BY id",
                r -> new TraceOrdre(r.getLong("tontine_id"), r.getLong("auteur_id"),
                        r.getObject("date_trace", LocalDateTime.class), r.getString("description")),
                tontineId);
    }
}
