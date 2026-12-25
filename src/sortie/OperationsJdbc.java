package sortie;

import domaine.modele.Operation;
import domaine.modele.TypeOperation;
import domaine.port.DepotOperations;
import java.time.LocalDateTime;
import java.util.List;

public class OperationsJdbc implements DepotOperations {
    private final Base base;

    public OperationsJdbc(Base base) {
        this.base = base;
    }

    @Override
    public Operation ajouter(Operation o) {
        long id = base.inserer("INSERT INTO operations (tontine_id, membre_id, periode, type, montant, "
                        + "date_operation, auteur_id, origine_id, motif, reference) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)",
                o.tontineId(), o.membreId(), o.periode(), o.type().name(), o.montant(), o.date(), o.auteurId(),
                o.origineId(), o.motif(), o.reference());
        return new Operation(id, o.tontineId(), o.membreId(), o.periode(), o.type(), o.montant(), o.date(),
                o.auteurId(), o.origineId(), o.motif(), o.reference());
    }

    @Override
    public List<Operation> deLaTontine(long tontineId) {
        return base.lister("SELECT * FROM operations WHERE tontine_id = ? ORDER BY id",
                r -> new Operation(r.getLong("id"), r.getLong("tontine_id"), r.getLong("membre_id"),
                        r.getInt("periode"), TypeOperation.valueOf(r.getString("type")), r.getLong("montant"),
                        r.getObject("date_operation", LocalDateTime.class), r.getLong("auteur_id"),
                        r.getObject("origine_id", Long.class), r.getString("motif"), r.getString("reference")),
                tontineId);
    }
}
