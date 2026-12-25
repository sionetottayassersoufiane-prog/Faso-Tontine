package tests;

import static org.junit.jupiter.api.Assertions.*;

import domaine.modele.*;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.function.Executable;

class ReglesDeGestionTest {
    private Memoire m;

    @BeforeEach
    void preparer() {
        m = Memoire.songTaaba();
        m.calendrier.tirerAuSort(m.tontine, m.presidente);
    }

    private static void viole(String regle, Executable action) {
        assertEquals(regle, assertThrows(RegleViolee.class, action).regle());
    }

    @Test
    void rg01_leTelephoneAExactementHuitChiffres() {
        viole("RG01", () -> m.auth.creerCompte("7000000", "1234"));
        viole("RG01", () -> m.auth.creerCompte("700000010", "1234"));
        viole("RG01", () -> m.auth.creerCompte("7000000a", "1234"));
    }

    @Test
    void rg02_unTelephoneEstUniqueDansUneTontineMaisPartageEntreTontines() {
        Memoire neuve = new Memoire();
        neuve.auth.creerCompte("70000001", "1234");
        var demain = neuve.horloge.instant.toLocalDate().plusDays(1);
        long a = neuve.service.creer("70000001", "Awa", Sexe.FEMME, "A", 1000, Periodicite.HEBDOMADAIRE, 5, demain).id();
        long b = neuve.service.creer("70000001", "Awa", Sexe.FEMME, "B", 1000, Periodicite.MENSUELLE, 5, demain).id();
        long chezA = neuve.membres.get(0).id();
        viole("RG02", () -> neuve.service.inscrire(a, chezA, "Double", "70000001", Sexe.HOMME, Role.MEMBRE, "1234"));
        assertEquals(2, neuve.service.adhesions("70000001").size());
        assertNotEquals(a, b);
    }

    @Test
    void rg03_laCotisationEstStrictementPositive() {
        var demain = m.horloge.instant.toLocalDate().plusDays(1);
        viole("RG03", () -> m.service.creer("70000001", "Awa", Sexe.FEMME, "Nulle", 0, Periodicite.HEBDOMADAIRE, 5, demain));
        viole("RG03", () -> m.service.creer("70000001", "Awa", Sexe.FEMME, "Moins", -5, Periodicite.HEBDOMADAIRE, 5, demain));
    }

    @Test
    void rg04_laTreiziemeInscriptionEstRefusee() {
        viole("RG04", () -> m.service.inscrire(m.tontine, m.presidente, "Treize", "70000013", Sexe.HOMME, Role.MEMBRE, "1234"));
    }

    @Test
    void rg04_plusDInscriptionApresLeDebutDuCycle() {
        m.service.desactiver(m.tontine, m.presidente, m.membre("70000003"));
        m.horloge.avancer(Duration.ofDays(6));
        viole("RG04", () -> m.service.inscrire(m.tontine, m.presidente, "Tard", "70000013", Sexe.HOMME, Role.MEMBRE, "1234"));
    }

    @Test
    void rg05_uneSeuleCotisationParPeriode() {
        long salif = m.membre("70000005");
        m.cotisations.enregistrer(m.tontine, m.presidente, salif, 1);
        viole("RG05", () -> m.cotisations.enregistrer(m.tontine, m.presidente, salif, 1));
    }

    @Test
    void rg06_aQuaranteHuitHeuresPileIlNyAPasDePenalite() {
        m.horloge.instant = m.depots.tontines().trouver(m.tontine).orElseThrow().limiteSansPenalite(1);
        long salif = m.membre("70000005");
        m.cotisations.enregistrer(m.tontine, m.presidente, salif, 1);
        assertEquals(0, m.cotisations.solde(m.tontine, salif).penalitesDues());
    }

    @Test
    void rg06_troisJoursDeRetardCoutentCinqCentsFrancs() {
        m.horloge.instant = m.depots.tontines().trouver(m.tontine).orElseThrow().echeance(2).plusDays(3);
        long salif = m.membre("70000005");
        m.cotisations.enregistrer(m.tontine, m.presidente, salif, 2);
        assertEquals(500, m.cotisations.solde(m.tontine, salif).penalitesDues());
    }

    @Test
    void rg07_chaqueMembreBeneficieExactementUneFois() {
        var lignes = m.calendrier.calendrier(m.tontine, m.presidente);
        assertEquals(12, lignes.size());
        assertEquals(12, lignes.stream().map(l -> l.beneficiaire().id()).distinct().count());
        List<Long> avecDoublon = new ArrayList<>(m.membres.stream().map(Membre::id).toList());
        avecDoublon.set(1, avecDoublon.get(0));
        viole("RG07", () -> m.calendrier.ordonner(m.tontine, m.presidente, avecDoublon));
    }

    @Test
    void rg08_laCagnotteDeSongTaabaVautSoixanteMille() {
        m.toutLeMondeCotise(1);
        assertEquals(60_000, m.calendrier.verser(m.tontine, m.presidente, 1).montant());
    }

    @Test
    void rg08_leVersementEstBloqueTantQuUnMembreNAPasPaye() {
        for (Membre x : m.membres) {
            if (!x.telephone().equals("70000009")) {
                m.cotisations.enregistrer(m.tontine, m.presidente, x.id(), 3);
            }
        }
        viole("RG08", () -> m.calendrier.verser(m.tontine, m.presidente, 3));
    }

    @Test
    void rg09_unMembreNeValidePasDeVersement() {
        m.toutLeMondeCotise(1);
        viole("RG09", () -> m.calendrier.verser(m.tontine, m.membre("70000003"), 1));
        assertNotNull(m.calendrier.verser(m.tontine, m.membre("70000002"), 1));
    }

    @Test
    void rg09_seuleLaPresidenteChangeLOrdreEtAvantLeCycle() {
        viole("RG09", () -> m.calendrier.tirerAuSort(m.tontine, m.membre("70000002")));
        m.horloge.avancer(Duration.ofDays(10));
        viole("RG09", () -> m.calendrier.tirerAuSort(m.tontine, m.presidente));
    }

    @Test
    void rg10_uneErreurSeCorrigeParUneOperationInverseSignee() {
        m.horloge.instant = m.depots.tontines().trouver(m.tontine).orElseThrow().echeance(1).plusDays(3);
        long salif = m.membre("70000005");
        Operation cotisation = m.cotisations.enregistrer(m.tontine, m.presidente, salif, 1);
        int avant = m.operations.size();
        m.cotisations.corriger(m.tontine, m.membre("70000002"), cotisation.id(), "Erreur de membre");
        assertEquals(avant + 2, m.operations.size());
        assertEquals(cotisation, m.operations.get((int) cotisation.id() - 1));
        assertEquals(0, m.cotisations.solde(m.tontine, salif).cotise());
        assertEquals(0, m.cotisations.solde(m.tontine, salif).penalitesDues());
        assertEquals(m.membre("70000002"), m.operations.get(avant).auteurId());
        viole("RG10", () -> m.cotisations.corriger(m.tontine, m.presidente, cotisation.id(), "Encore"));
        assertNotNull(m.cotisations.enregistrer(m.tontine, m.presidente, salif, 1));
    }

    @Test
    void rg11_troisCodesErronesBloquentQuinzeMinutes() {
        for (int i = 0; i < 3; i++) {
            viole("RG11", () -> m.auth.connecter("70000001", "0000"));
        }
        viole("RG11", () -> m.auth.connecter("70000001", "1234"));
        m.horloge.avancer(Duration.ofMinutes(16));
        assertEquals("70000001", m.auth.connecter("70000001", "1234"));
    }

    @Test
    void mobileMoneySaisiExigeUneReferenceUnique() {
        long salif = m.membre("70000005");
        viole("F2", () -> m.cotisations.enregistrer(m.tontine, m.presidente, salif, 1, "ORANGE_MONEY", " "));
        m.cotisations.enregistrer(m.tontine, m.presidente, salif, 1, "ORANGE_MONEY", "OM-8F3A21");
        viole("F2", () -> m.cotisations.enregistrer(m.tontine, m.presidente, m.membre("70000006"), 1,
                "ORANGE_MONEY", "om-8f3a21"));
    }

    @Test
    void unNumeroMasqueNeSertPasAContournerRg01() {
        m.service.desactiver(m.tontine, m.presidente, m.membre("70000003"));
        viole("RG01", () -> m.service.inscrire(m.tontine, m.presidente, "Ruse", "Masqué", Sexe.HOMME, Role.MEMBRE, "1234"));
    }

    @Test
    void chaqueChangementDOrdreLaisseUneTrace() {
        m.calendrier.tirerAuSort(m.tontine, m.presidente);
        m.service.desactiver(m.tontine, m.presidente, m.membre("70000003"));
        assertEquals(3, m.calendrier.historiqueOrdre(m.tontine, m.presidente).size());
    }

    @Test
    void annulerUnePenaliteAnnuleAussiSonReglement() {
        m.horloge.instant = m.depots.tontines().trouver(m.tontine).orElseThrow().echeance(1).plusDays(3);
        long salif = m.membre("70000005");
        m.cotisations.enregistrer(m.tontine, m.presidente, salif, 1);
        m.cotisations.reglerPenalite(m.tontine, m.presidente, salif, 1);
        Operation penalite = m.operations.stream().filter(o -> o.type() == TypeOperation.PENALITE).findFirst()
                .orElseThrow();
        m.cotisations.corriger(m.tontine, m.presidente, penalite.id(), "Geste accordé");
        assertEquals(0, m.cotisations.solde(m.tontine, salif).penalitesDues());
        assertEquals(5000, m.cotisations.solde(m.tontine, salif).cotise());
    }

    @Test
    void unCompteOuvertAvantLInscriptionNeDonnePasAccesALaTontine() {
        m.service.desactiver(m.tontine, m.presidente, m.membre("70000003"));
        m.auth.creerCompte("70000020", "9999");
        m.service.inscrire(m.tontine, m.presidente, "Nouveau", "70000020", Sexe.HOMME, Role.MEMBRE, "4321");
        viole("RG11", () -> m.auth.connecter("70000020", "9999"));
        assertEquals("70000020", m.auth.connecter("70000020", "4321"));
    }

    @Test
    void unNouveauVersementApresCorrectionEstAnnonce() {
        m.toutLeMondeCotise(1);
        Operation premier = m.calendrier.verser(m.tontine, m.presidente, 1);
        m.cotisations.corriger(m.tontine, m.presidente, premier.id(), "Erreur de caisse");
        m.calendrier.verser(m.tontine, m.presidente, 1);
        assertEquals(24, m.messages.stream().filter(x -> x.type() == TypeMessage.BENEFICIAIRE).count());
    }

    @Test
    void laPeriodeEnCoursAvanceApresLeVersement() {
        assertEquals(1, m.cotisations.periodeEnCours(m.tontine, m.presidente));
        m.toutLeMondeCotise(1);
        m.calendrier.verser(m.tontine, m.presidente, 1);
        assertEquals(2, m.cotisations.periodeEnCours(m.tontine, m.presidente));
    }

    @Test
    void unMembreNeVoitPasLesNumerosDesAutres() {
        long issouf = m.membre("70000003");
        long visibles = m.service.membres(m.tontine, issouf).stream()
                .filter(x -> x.telephone().matches("[0-9]{8}")).count();
        assertEquals(1, visibles);
    }
}
