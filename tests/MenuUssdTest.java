package tests;

import static org.junit.jupiter.api.Assertions.*;

import entree.MenuUssd;
import java.time.Duration;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class MenuUssdTest {
    private Memoire m;
    private MenuUssd ussd;

    @BeforeEach
    void preparer() {
        m = Memoire.songTaaba();
        m.calendrier.tirerAuSort(m.tontine, m.presidente);
        ussd = new MenuUssd(m.auth, m.service, m.calendrier, m.cotisations, m.horloge, m.recus);
    }

    private MenuUssd.Reponse saisir(String telephone, String saisie) {
        MenuUssd.Reponse r = ussd.traiter("s-" + telephone, telephone, saisie);
        assertTrue(r.texte().length() <= MenuUssd.LONGUEUR_MAX, r.texte());
        return r;
    }

    @Test
    void f10_paiementCompletEnQuatreEcrans() {
        saisir("70000005", "*144*88#");
        saisir("70000005", "1234");
        assertTrue(saisir("70000005", "4").texte().contains("période 1"));
        MenuUssd.Reponse fin = saisir("70000005", "1");
        assertTrue(fin.fin());
        assertTrue(fin.texte().contains("Demande envoyée"));
        assertEquals(5000, m.cotisations.solde(m.tontine, m.membre("70000005")).cotise());
    }

    @Test
    void f10_leNumeroEnNeufEstRefuseParLOperateur() {
        saisir("70000009", "*144*88#");
        saisir("70000009", "1234");
        saisir("70000009", "4");
        assertTrue(saisir("70000009", "2").texte().contains("refusé"));
        assertTrue(m.operations.isEmpty());
    }

    @Test
    void f10_laSessionExpireApresSoixanteSecondes() {
        saisir("70000005", "*144*88#");
        m.horloge.avancer(Duration.ofSeconds(61));
        MenuUssd.Reponse r = saisir("70000005", "1234");
        assertTrue(r.fin());
        assertTrue(r.texte().contains("expirée"));
    }

    @Test
    void f10_unPinErroneEstRefuse() {
        saisir("70000005", "*144*88#");
        MenuUssd.Reponse r = saisir("70000005", "9999");
        assertTrue(r.fin());
        assertTrue(r.texte().contains("incorrect"));
    }

    @Test
    void f10_leMenuDonneSoldeEcheanceEtBeneficiaire() {
        for (String choix : new String[]{"1", "2", "3"}) {
            saisir("70000005", "*144*88#");
            saisir("70000005", "1234");
            assertTrue(saisir("70000005", choix).fin());
        }
    }

    @Test
    void f10_leMembreLitSonRecuEtLaPresidenceLeVerifie() {
        saisir("70000005", "*144*88#");
        saisir("70000005", "1234");
        saisir("70000005", "4");
        saisir("70000005", "1");
        saisir("70000005", "*144*88#");
        saisir("70000005", "1234");
        String recu = saisir("70000005", "5").texte();
        String code = recu.substring(recu.indexOf("Code ") + 5);
        saisir("70000001", "*144*88#");
        assertTrue(saisir("70000001", "1234").texte().contains("Vérifier un reçu"));
        saisir("70000001", "6");
        assertTrue(saisir("70000001", code).texte().contains("Paiement confirmé"));
        saisir("70000005", "*144*88#");
        assertFalse(saisir("70000005", "1234").texte().contains("Vérifier"));
        assertTrue(saisir("70000005", "6").texte().contains("invalide"));
    }
}
