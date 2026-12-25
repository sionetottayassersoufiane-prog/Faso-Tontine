package sortie;

import domaine.modele.Recu;
import domaine.modele.TypeOperation;
import domaine.port.DepotRecus;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public class RecusJdbc implements DepotRecus {
    private final Base base;

    public RecusJdbc(Base base) {
        this.base = base;
    }

    @Override
    public Recu ajouter(Recu r) {
        long id = base.inserer("INSERT INTO recus (operation_id, tontine_id, membre_id, nature, montant, penalite_due, "
                        + "membre, telephone_masque, tontine, periode, periodes, mode, reference, date_paiement, "
                        + "date_emission, code, jeton) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)",
                r.operationId(), r.tontineId(), r.membreId(), r.nature().name(), r.montant(), r.penaliteDue(),
                r.membre(), r.telephoneMasque(), r.tontine(), r.periode(), r.periodes(), r.mode(), r.reference(),
                r.paiement(), r.emission(), r.code(), r.jeton());
        return trouver(id).orElseThrow();
    }

    @Override
    public Optional<Recu> trouver(long id) {
        return base.un("SELECT * FROM recus WHERE id = ?", RecusJdbc::lire, id);
    }

    @Override
    public Optional<Recu> parOperation(long operationId) {
        return base.un("SELECT * FROM recus WHERE operation_id = ?", RecusJdbc::lire, operationId);
    }

    @Override
    public Optional<Recu> parCode(String code) {
        return base.un("SELECT * FROM recus WHERE code = ?", RecusJdbc::lire, code);
    }

    @Override
    public Optional<Recu> parJeton(String jeton) {
        return base.un("SELECT * FROM recus WHERE jeton = ?", RecusJdbc::lire, jeton);
    }

    @Override
    public List<Recu> duMembre(long membreId) {
        return base.lister("SELECT * FROM recus WHERE membre_id = ? ORDER BY id DESC", RecusJdbc::lire, membreId);
    }

    @Override
    public void tracerVerification(long tontineId, long acteurId, Long recuId, String resultat, LocalDateTime date) {
        base.modifier("INSERT INTO verifications_recus (tontine_id, acteur_id, recu_id, resultat, date_verification) "
                + "VALUES (?, ?, ?, ?, ?)", tontineId, acteurId, recuId, resultat, date);
    }

    @Override
    public int echecsDepuis(long acteurId, LocalDateTime depuis) {
        return base.un("SELECT COUNT(*) AS n FROM verifications_recus WHERE acteur_id = ? "
                + "AND resultat = 'INTROUVABLE' AND date_verification > ?", r -> r.getInt("n"), acteurId, depuis)
                .orElse(0);
    }

    private static Recu lire(ResultSet r) throws SQLException {
        return new Recu(r.getLong("id"), r.getLong("operation_id"), r.getLong("tontine_id"), r.getLong("membre_id"),
                TypeOperation.valueOf(r.getString("nature")), r.getLong("montant"), r.getLong("penalite_due"),
                r.getString("membre"), r.getString("telephone_masque"), r.getString("tontine"), r.getInt("periode"),
                r.getInt("periodes"), r.getString("mode"), r.getString("reference"),
                r.getObject("date_paiement", LocalDateTime.class), r.getObject("date_emission", LocalDateTime.class),
                r.getString("code"), r.getString("jeton"));
    }
}
