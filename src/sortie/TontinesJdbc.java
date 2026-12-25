package sortie;

import domaine.modele.Periodicite;
import domaine.modele.Tontine;
import domaine.port.DepotTontines;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public class TontinesJdbc implements DepotTontines {
    private final Base base;

    public TontinesJdbc(Base base) {
        this.base = base;
    }

    @Override
    public Tontine creer(Tontine t) {
        long id = base.inserer("INSERT INTO tontines (nom, montant, periodicite, max_membres, date_debut) "
                        + "VALUES (?, ?, ?, ?, ?)",
                t.nom(), t.montant(), t.periodicite().name(), t.maxMembres(), t.dateDebut());
        return new Tontine(id, t.nom(), t.montant(), t.periodicite(), t.maxMembres(), t.dateDebut());
    }

    @Override
    public Optional<Tontine> trouver(long id) {
        return base.un("SELECT * FROM tontines WHERE id = ?", TontinesJdbc::lire, id);
    }

    @Override
    public List<Tontine> toutes() {
        return base.lister("SELECT * FROM tontines ORDER BY id", TontinesJdbc::lire);
    }

    @Override
    public void verrouiller(long id) {
        base.lister("SELECT id FROM tontines WHERE id = ? FOR UPDATE", r -> r.getLong(1), id);
    }

    private static Tontine lire(ResultSet r) throws SQLException {
        return new Tontine(r.getLong("id"), r.getString("nom"), r.getLong("montant"),
                Periodicite.valueOf(r.getString("periodicite")), r.getInt("max_membres"),
                r.getObject("date_debut", LocalDate.class));
    }
}
