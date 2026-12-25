package sortie;

import domaine.port.PaiementMobile;

public class PaiementSimule implements PaiementMobile {
    @Override
    public boolean debiter(String operateur, String telephone, long montant, String reference) {
        System.out.println("PAIEMENT SIMULE | " + operateur + " | " + telephone + " | " + montant + " | "
                + reference);
        return !telephone.endsWith("9") && montant <= 500_000;
    }
}
