package tests;

import static org.junit.jupiter.api.Assertions.*;

import domaine.modele.*;
import java.time.Duration;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class NotificationsTest {
    private Memoire m;

    @BeforeEach
    void preparer() {
        m = Memoire.songTaaba();
        m.calendrier.tirerAuSort(m.tontine, m.presidente);
    }

    private long nombre(TypeMessage type) {
        return m.messages.stream().filter(x -> x.type() == type).count();
    }

    @Test
    void f6_lesQuatreTypesDeMessagesPartent() {
        m.horloge.instant = m.depots.tontines().trouver(m.tontine).orElseThrow().echeance(1).minusDays(1);
        m.notifications.programmerEcheances();
        m.horloge.avancer(Duration.ofDays(4));
        m.notifications.programmerEcheances();
        m.toutLeMondeCotise(1);
        m.calendrier.verser(m.tontine, m.presidente, 1);
        m.notifications.traiterFile();
        for (TypeMessage type : TypeMessage.values()) {
            assertEquals(12, nombre(type), type.name());
        }
        assertEquals(48, m.sms.envois.size());
        assertTrue(m.messages.stream().allMatch(x -> x.texte().length() <= 160));
    }

    @Test
    void f6_aucunDoublonMemeSiLaProgrammationEstRelancee() {
        m.horloge.instant = m.depots.tontines().trouver(m.tontine).orElseThrow().echeance(1).minusDays(1);
        assertEquals(12, m.notifications.programmerEcheances());
        assertEquals(0, m.notifications.programmerEcheances());
        assertEquals(12, m.notifications.traiterFile());
        assertEquals(0, m.notifications.traiterFile());
    }

    @Test
    void f6_unCanalEnPanneEstRemplace() {
        m.sms.enPanne = true;
        m.cotisations.enregistrer(m.tontine, m.presidente, m.presidente, 1);
        assertEquals(0, m.notifications.traiterFile());
        assertEquals(1, m.notifications.traiterFile());
        assertEquals("WHATSAPP", m.messages.get(0).canalUtilise());
        assertEquals(StatutMessage.ENVOYE, m.messages.get(0).statut());
    }

    @Test
    void f6_abandonApresTroisTentatives() {
        m.sms.enPanne = true;
        m.whatsapp.enPanne = true;
        m.cotisations.enregistrer(m.tontine, m.presidente, m.presidente, 1);
        for (int i = 0; i < 5; i++) {
            m.notifications.traiterFile();
        }
        assertEquals(StatutMessage.ECHEC, m.messages.get(0).statut());
        assertEquals(3, m.messages.get(0).tentatives());
    }

    @Test
    void f6_leCanalPrefereEstEssayeEnPremier() {
        m.service.choisirCanal(m.presidente, "EMAIL", "awa@exemple.bf");
        m.cotisations.enregistrer(m.tontine, m.presidente, m.presidente, 1);
        m.notifications.traiterFile();
        assertEquals(1, m.email.envois.size());
        assertTrue(m.sms.envois.isEmpty());
    }

    @Test
    void laRelanceViseLesImpayesUneSeuleFoisParJour() {
        Memoire m = Memoire.songTaaba();
        m.calendrier.tirerAuSort(m.tontine, m.presidente);
        m.cotisations.enregistrer(m.tontine, m.presidente, m.membre("70000005"), 1);
        assertEquals(11, m.notifications.relancer(m.tontine, m.presidente, 1));
        assertEquals(0, m.notifications.relancer(m.tontine, m.presidente, 1));
        assertThrows(domaine.modele.AccesRefuse.class,
                () -> m.notifications.relancer(m.tontine, m.membre("70000003"), 1));
    }

    @Test
    void seulUnMessageEnEchecSeRenvoie() {
        Memoire m = Memoire.songTaaba();
        m.messages.add(new domaine.modele.Message(99, "X", m.presidente, domaine.modele.TypeMessage.RAPPEL, "Essai",
                domaine.modele.StatutMessage.ECHEC, 3, "SMS", m.horloge.instant));
        m.notifications.renvoyer(m.tontine, m.presidente, 99);
        assertEquals(domaine.modele.StatutMessage.EN_ATTENTE, m.messages.get(0).statut());
        assertThrows(domaine.modele.RegleViolee.class, () -> m.notifications.renvoyer(m.tontine, m.presidente, 99));
    }
}
