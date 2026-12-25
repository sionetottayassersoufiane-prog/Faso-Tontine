package sortie;

import domaine.modele.Membre;
import domaine.modele.Role;
import domaine.modele.Sexe;
import domaine.port.DepotMembres;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public class MembresJdbc implements DepotMembres {
    private final Base base;

    public MembresJdbc(Base base) {
        this.base = base;
    }

    @Override
    public Membre ajouter(Membre m) {
        long id = base.inserer("INSERT INTO membres (tontine_id, nom, telephone, role, actif, canal, email, sexe) "
                        + "VALUES (?, ?, ?, ?, ?, ?, ?, ?)",
                m.tontineId(), m.nom(), m.telephone(), m.role().name(), m.actif(), m.canal(), m.email(),
                m.sexe().name());
        return new Membre(id, m.tontineId(), m.nom(), m.telephone(), m.role(), m.actif(), m.canal(), m.email(), m.sexe());
    }

    @Override
    public void modifier(Membre m) {
        base.modifier("UPDATE membres SET nom = ?, telephone = ?, role = ?, actif = ?, canal = ?, email = ?, "
                        + "sexe = ? WHERE id = ?",
                m.nom(), m.telephone(), m.role().name(), m.actif(), m.canal(), m.email(), m.sexe().name(), m.id());
    }

    @Override
    public Optional<Membre> trouver(long id) {
        return base.un("SELECT * FROM membres WHERE id = ?", MembresJdbc::lire, id);
    }

    @Override
    public List<Membre> deLaTontine(long tontineId) {
        return base.lister("SELECT * FROM membres WHERE tontine_id = ? ORDER BY id", MembresJdbc::lire, tontineId);
    }

    @Override
    public List<Membre> parTelephone(String telephone) {
        return base.lister("SELECT * FROM membres WHERE telephone = ? ORDER BY id", MembresJdbc::lire, telephone);
    }

    private static Membre lire(ResultSet r) throws SQLException {
        return new Membre(r.getLong("id"), r.getLong("tontine_id"), r.getString("nom"), r.getString("telephone"),
                Role.valueOf(r.getString("role")), r.getBoolean("actif"), r.getString("canal"),
                r.getString("email"), Sexe.valueOf(r.getString("sexe")));
    }
}
