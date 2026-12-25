package verification;

import domaine.modele.AccesRefuse;
import domaine.modele.Compte;
import domaine.modele.RegleViolee;
import domaine.port.DepotComptes;
import domaine.port.HacheurPin;
import domaine.port.Horloge;
import domaine.port.Notificateur;
import domaine.port.Transaction;
import domaine.service.Depots;
import entree.MenuUssd;
import domaine.service.ServiceAuthentification;
import domaine.service.ServiceNotifications;
import entree.Session;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import sortie.HacheurPbkdf2;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Supplier;

import static org.junit.jupiter.api.Assertions.*;

class VerificationsLotNandjaTest {
    private final AtomicReference<LocalDateTime> maintenant =
            new AtomicReference<>(LocalDateTime.of(2026, 12, 25, 10, 0));
    private final Map<String, Compte> comptes = new HashMap<>();
    private ServiceAuthentification authentification;

    private final DepotComptes depotComptes = new DepotComptes() {
        @Override
        public Optional<Compte> trouver(String telephone) {
            return Optional.ofNullable(comptes.get(telephone));
        }

        @Override
        public void enregistrer(Compte compte) {
            comptes.put(compte.telephone(), compte);
        }
    };

    private final HacheurPin hacheurTest = new HacheurPin() {
        @Override
        public String hacher(String pin) {
            return "test:" + pin;
        }

        @Override
        public boolean verifier(String pin, String empreinte) {
            return empreinte.equals(hacher(pin));
        }
    };

    @BeforeEach
    void preparerAuthentification() {
        comptes.clear();
        Horloge horloge = maintenant::get;
        Transaction transaction = new Transaction() {
            @Override
            public <T> T executer(Supplier<T> action) {
                return action.get();
            }
        };
        Depots depots = new Depots(null, null, depotComptes, null, null, null,
                transaction, horloge, null, null);
        authentification = new ServiceAuthentification(depots, hacheurTest);
        maintenant.set(LocalDateTime.of(2026, 12, 25, 10, 0));
    }

    @Test
    void creationCompteEtConnexionValide() {
        authentification.creerCompte("70123456", "1234");
        assertEquals("70123456", authentification.connecter("70123456", "1234"));
        assertEquals(0, comptes.get("70123456").echecs());
    }

    @Test
    void creationRefuseUnTelephoneInvalide() {
        assertThrows(RegleViolee.class, () -> authentification.creerCompte("70123", "1234"));
        assertTrue(comptes.isEmpty());
    }

    @Test
    void creationRefuseUnPinQuiNeContientPasQuatreChiffres() {
        assertThrows(RegleViolee.class, () -> authentification.creerCompte("70123456", "12a4"));
        assertTrue(comptes.isEmpty());
    }

    @Test
    void creationRefuseUnCompteExistant() {
        authentification.creerCompte("70123456", "1234");
        assertThrows(RegleViolee.class, () -> authentification.creerCompte("70123456", "5678"));
    }

    @Test
    void troisEchecsVerrouillentLeComptePendantQuinzeMinutes() {
        authentification.creerCompte("70123456", "1234");
        for (int i = 0; i < 3; i++) {
            assertThrows(AccesRefuse.class, () -> authentification.connecter("70123456", "0000"));
        }
        assertNotNull(comptes.get("70123456").bloqueJusqua());
        assertThrows(AccesRefuse.class, () -> authentification.connecter("70123456", "1234"));
        maintenant.updateAndGet(t -> t.plusMinutes(15));
        assertEquals("70123456", authentification.connecter("70123456", "1234"));
    }

    @Test
    void uneConnexionReussieReinitialiseLeCompteurDEchecs() {
        authentification.creerCompte("70123456", "1234");
        assertThrows(AccesRefuse.class, () -> authentification.connecter("70123456", "0000"));
        authentification.connecter("70123456", "1234");
        assertEquals(0, comptes.get("70123456").echecs());
    }

    @Test
    void changementPinInvalideLAncienCodeEtAccepteLeNouveau() {
        authentification.creerCompte("70123456", "1234");
        authentification.changerPin("70123456", "1234", "5678");

        assertThrows(AccesRefuse.class, () -> authentification.connecter("70123456", "1234"));
        assertEquals("70123456", authentification.connecter("70123456", "5678"));
        assertEquals(0, comptes.get("70123456").echecs());
    }

    @Test
    void changementPinRefuseUnNouveauCodeMalFormeSansModifierLeCompte() {
        authentification.creerCompte("70123456", "1234");

        assertThrows(RegleViolee.class, () -> authentification.changerPin("70123456", "1234", "12x4"));
        assertEquals("70123456", authentification.connecter("70123456", "1234"));
    }

    @Test
    void hachagePbkdf2UtiliseUnSelEtVerifieLePin() {
        HacheurPbkdf2 hacheur = new HacheurPbkdf2();
        String empreinte = hacheur.hacher("1234");
        assertNotEquals(empreinte, hacheur.hacher("1234"));
        assertTrue(hacheur.verifier("1234", empreinte));
        assertFalse(hacheur.verifier("9999", empreinte));
    }

    @Test
    void menuUssdOuvreUneSessionAuCodeCourt() {
        MenuUssd menu = menuUssd();
        MenuUssd.Reponse reponse = menu.traiter("session-1", "70123456", MenuUssd.CODE);
        assertFalse(reponse.fin());
        assertTrue(reponse.texte().contains("code PIN"));
    }

    @Test
    void menuUssdRefuseUneSessionAssocieeAUnAutreTelephone() {
        MenuUssd menu = menuUssd();
        menu.traiter("session-2", "70123456", MenuUssd.CODE);
        MenuUssd.Reponse reponse = menu.traiter("session-2", "70987654", "1234");
        assertTrue(reponse.fin());
        assertTrue(reponse.texte().contains("expirée"));
    }

    @Test
    void menuUssdExpireApresSoixanteSecondesInactives() {
        MenuUssd menu = menuUssd();
        menu.traiter("session-3", "70123456", MenuUssd.CODE);
        maintenant.updateAndGet(t -> t.plusSeconds(61));
        MenuUssd.Reponse reponse = menu.traiter("session-3", "70123456", "1234");
        assertTrue(reponse.fin());
        assertTrue(reponse.texte().contains("expirée"));
    }

    @Test
    void sessionGenereUnJetonCsrfEtConserveSesValeurs() {
        Session session = new Session();
        assertNotNull(session.csrf());
        assertFalse(session.csrf().isBlank());
        session.ecrire("telephone", "70123456");
        assertEquals("70123456", session.<String>lire("telephone"));
    }

    @Test
    void sessionsDistinctesOntDesJetonsCsrfDifferents() {
        assertNotEquals(new Session().csrf(), new Session().csrf());
    }

    @Test
    void notificationsExposeLesCanauxDisponiblesSansDependreDeLaBase() {
        Notificateur sms = notificateur("SMS");
        Notificateur email = notificateur("EMAIL");
        Depots depotsVides = new Depots(null, null, null, null, null, null,
                null, null, null, null);
        ServiceNotifications notifications =
                new ServiceNotifications(depotsVides, List.of(sms, email));
        assertEquals(List.of("SMS", "EMAIL"), notifications.canauxDisponibles());
    }

    @Test
    void listeDesCanauxExposeeEstNonModifiable() {
        Depots depotsVides = new Depots(null, null, null, null, null, null,
                null, null, null, null);
        ServiceNotifications notifications =
                new ServiceNotifications(depotsVides, List.of(notificateur("SMS")));
        List<String> canaux = notifications.canauxDisponibles();
        assertThrows(UnsupportedOperationException.class, () -> canaux.add("INCONNU"));
    }

    private MenuUssd menuUssd() {
        Horloge horloge = maintenant::get;
        return new MenuUssd(null, null, null, null, horloge, null);
    }

    private static Notificateur notificateur(String nom) {
        return new Notificateur() {
            @Override
            public String canal() {
                return nom;
            }

            @Override
            public boolean peutJoindre(domaine.modele.Membre membre) {
                return true;
            }

            @Override
            public boolean envoyer(domaine.modele.Membre membre, String texte) {
                return true;
            }
        };
    }
}
