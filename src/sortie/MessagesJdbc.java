package sortie;

import domaine.modele.Message;
import domaine.modele.StatutMessage;
import domaine.modele.TypeMessage;
import domaine.port.DepotMessages;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;

public class MessagesJdbc implements DepotMessages {
    private final Base base;

    public MessagesJdbc(Base base) {
        this.base = base;
    }

    @Override
    public boolean ajouterSiAbsent(Message m) {
        return base.modifier("INSERT INTO messages (cle, membre_id, type, texte, statut, tentatives, canal_utilise, "
                        + "cree_le) VALUES (?, ?, ?, ?, ?, ?, ?, ?) ON CONFLICT (cle) DO NOTHING",
                m.cle(), m.membreId(), m.type().name(), m.texte(), m.statut().name(), m.tentatives(),
                m.canalUtilise(), m.creeLe()) == 1;
    }

    @Override
    public List<Message> reserverEnAttente(int limite) {
        return base.lister("SELECT * FROM messages WHERE statut = 'EN_ATTENTE' ORDER BY id LIMIT ? "
                + "FOR UPDATE SKIP LOCKED", MessagesJdbc::lire, limite);
    }

    @Override
    public void modifier(Message m) {
        base.modifier("UPDATE messages SET statut = ?, tentatives = ?, canal_utilise = ? WHERE id = ?",
                m.statut().name(), m.tentatives(), m.canalUtilise(), m.id());
    }

    @Override
    public List<Message> recents(long tontineId, int limite) {
        return base.lister("SELECT s.* FROM messages s JOIN membres m ON m.id = s.membre_id "
                + "WHERE m.tontine_id = ? ORDER BY s.id DESC LIMIT ?", MessagesJdbc::lire, tontineId, limite);
    }

    private static Message lire(ResultSet r) throws SQLException {
        return new Message(r.getLong("id"), r.getString("cle"), r.getLong("membre_id"),
                TypeMessage.valueOf(r.getString("type")), r.getString("texte"),
                StatutMessage.valueOf(r.getString("statut")), r.getInt("tentatives"),
                r.getString("canal_utilise"), r.getObject("cree_le", LocalDateTime.class));
    }
}
