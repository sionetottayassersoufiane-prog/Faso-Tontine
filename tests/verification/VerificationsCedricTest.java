package tests;

import domaine.modele.RegleViolee;
import domaine.modele.Telephone;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Vérification personnelle de Cédric : RG01 — format du téléphone.
 * Le test couvre la normalisation des espaces et les entrées invalides.
 */
class VerificationsCedricTest {

    @Test
    void accepteHuitChiffresEtSupprimeLesEspaces() {
        assertEquals("70123456", Telephone.valider("70 123 456"));
    }

    @Test
    void refuseUnNumeroQuiNeContientPasExactementHuitChiffres() {
        RegleViolee erreur = assertThrows(
                RegleViolee.class,
                () -> Telephone.valider("7012345")
        );
        assertEquals("RG01", erreur.regle());
    }

    @Test
    void refuseUnNumeroNull() {
        RegleViolee erreur = assertThrows(
                RegleViolee.class,
                () -> Telephone.valider(null)
        );
        assertEquals("RG01", erreur.regle());
    }
}
