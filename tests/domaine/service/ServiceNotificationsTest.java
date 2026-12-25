package domaine.service;

import domaine.modele.Membre;
import domaine.modele.Message;
import domaine.modele.Role;
import domaine.modele.Sexe;
import domaine.modele.StatutMessage;
import domaine.modele.TypeMessage;
import domaine.port.DepotMembres;
import domaine.port.DepotMessages;
import domaine.port.Notificateur;
import domaine.port.Transaction;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Supplier;

import static org.junit.jupiter.api.Assertions.*;

class ServiceNotificationsTest {
    private static final Membre MEMBRE = new Membre(7, 1, "Awa", "70123456", Role.MEMBRE,
            true, "SMS", "awa@example.com", Sexe.FEMME);

    @Test
    void basculeVersLeCanalSuivantApresUnEchecSms() {
        FileMessages file = new FileMessages(messageInitial());
        Canal sms = new Canal("SMS", false, false);
        Canal whatsapp = new Canal("WHATSAPP", true, false);
        ServiceNotifications service = service(file, List.of(sms, whatsapp));

        assertEquals(0, service.traiterFile());
        assertEquals(StatutMessage.EN_ATTENTE, file.message.statut());
        assertEquals(1, file.message.tentatives());
        assertEquals("SMS", file.message.canalUtilise());
        assertEquals(1, sms.appels.get());
        assertEquals(0, whatsapp.appels.get());

        assertEquals(1, service.traiterFile());
        assertEquals(StatutMessage.ENVOYE, file.message.statut());
        assertEquals(2, file.message.tentatives());
        assertEquals("WHATSAPP", file.message.canalUtilise());
        assertEquals(1, whatsapp.appels.get());
    }

    @Test
    void respecteLeCanalPrefereDuMembreAvantLOrdreDeConfiguration() {
        FileMessages file = new FileMessages(messageInitial());
        Canal sms = new Canal("SMS", true, false);
        Canal email = new Canal("EMAIL", true, false);
        Membre membreEmail = MEMBRE.avecPreference("EMAIL", MEMBRE.email());
        ServiceNotifications service = service(file, List.of(sms, email), membreEmail);

        assertEquals(1, service.traiterFile());
        assertEquals("EMAIL", file.message.canalUtilise());
        assertEquals(0, sms.appels.get());
        assertEquals(1, email.appels.get());
    }

    @Test
    void marqueEnEchecUnMessageLorsquAucunCanalNePeutJoindreLeMembre() {
        FileMessages file = new FileMessages(messageInitial());
        Canal sms = new Canal("SMS", true, false, false);
        Canal email = new Canal("EMAIL", true, false, false);
        ServiceNotifications service = service(file, List.of(sms, email));

        assertEquals(0, service.traiterFile());
        assertEquals(StatutMessage.ECHEC, file.message.statut());
        assertEquals(1, file.message.tentatives());
        assertEquals("", file.message.canalUtilise());
        assertEquals(0, sms.appels.get());
        assertEquals(0, email.appels.get());
    }

    @Test
    void marqueLeMessageEnEchecApresTroisTentatives() {
        FileMessages file = new FileMessages(messageInitial());
        Canal sms = new Canal("SMS", false, false);
        ServiceNotifications service = service(file, List.of(sms));

        assertEquals(0, service.traiterFile());
        assertEquals(0, service.traiterFile());
        assertEquals(0, service.traiterFile());

        assertEquals(StatutMessage.ECHEC, file.message.statut());
        assertEquals(3, file.message.tentatives());
        assertEquals(3, sms.appels.get());
        assertEquals(0, service.traiterFile());
        assertEquals(3, sms.appels.get());
    }

    @Test
    void traiteUneExceptionDuCanalCommeUnEchecEtContinueLeCycle() {
        FileMessages file = new FileMessages(messageInitial());
        Canal sms = new Canal("SMS", false, true);
        Canal email = new Canal("EMAIL", true, false);
        ServiceNotifications service = service(file, List.of(sms, email));

        assertEquals(0, service.traiterFile());
        assertEquals(StatutMessage.EN_ATTENTE, file.message.statut());
        assertEquals(1, file.message.tentatives());

        assertEquals(1, service.traiterFile());
        assertEquals(StatutMessage.ENVOYE, file.message.statut());
        assertEquals("EMAIL", file.message.canalUtilise());
        assertEquals(1, sms.appels.get());
        assertEquals(1, email.appels.get());
    }

    private static ServiceNotifications service(FileMessages file, List<Notificateur> canaux) {
        return service(file, canaux, MEMBRE);
    }

    private static ServiceNotifications service(FileMessages file, List<Notificateur> canaux, Membre membreCible) {
        DepotMembres membres = new DepotMembres() {
            @Override public Membre ajouter(Membre membre) { return membre; }
            @Override public void modifier(Membre membre) { }
            @Override public Optional<Membre> trouver(long id) {
                return id == membreCible.id() ? Optional.of(membreCible) : Optional.empty();
            }
            @Override public List<Membre> deLaTontine(long tontineId) { return List.of(membreCible); }
            @Override public List<Membre> parTelephone(String telephone) { return List.of(membreCible); }
        };
        Transaction transaction = new Transaction() {
            @Override public <T> T executer(Supplier<T> action) { return action.get(); }
        };
        Depots depots = new Depots(null, membres, null, null, null, file, transaction,
                null, null, null);
        return new ServiceNotifications(depots, canaux);
    }

    private static Message messageInitial() {
        return new Message(42, "CLE-UNIQUE", MEMBRE.id(), TypeMessage.RAPPEL, "Rappel de cotisation",
                StatutMessage.EN_ATTENTE, 0, "", LocalDateTime.of(2026, 12, 25, 10, 0));
    }

    private static final class FileMessages implements DepotMessages {
        private Message message;

        private FileMessages(Message message) {
            this.message = message;
        }

        @Override public boolean ajouterSiAbsent(Message nouveau) {
            if (message != null && message.cle().equals(nouveau.cle())) return false;
            message = nouveau;
            return true;
        }
        @Override public List<Message> reserverEnAttente(int limite) {
            return message != null && message.statut() == StatutMessage.EN_ATTENTE
                    ? List.of(message) : List.of();
        }
        @Override public void modifier(Message nouveau) { message = nouveau; }
        @Override public List<Message> recents(long tontineId, int limite) {
            return message == null ? List.of() : List.of(message);
        }
    }

    private static final class Canal implements Notificateur {
        private final String nom;
        private final boolean resultat;
        private final boolean exception;
        private final boolean eligible;
        private final AtomicInteger appels = new AtomicInteger();

        private Canal(String nom, boolean resultat, boolean exception) {
            this(nom, resultat, exception, true);
        }

        private Canal(String nom, boolean resultat, boolean exception, boolean eligible) {
            this.nom = nom;
            this.resultat = resultat;
            this.exception = exception;
            this.eligible = eligible;
        }
        @Override public String canal() { return nom; }
        @Override public boolean peutJoindre(Membre membre) { return eligible; }
        @Override public boolean envoyer(Membre membre, String texte) {
            appels.incrementAndGet();
            if (exception) throw new IllegalStateException("Canal indisponible");
            return resultat;
        }
    }
}
