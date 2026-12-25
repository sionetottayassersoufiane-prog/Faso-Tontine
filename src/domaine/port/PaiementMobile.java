package domaine.port;

public interface PaiementMobile {
    boolean debiter(String operateur, String telephone, long montant, String reference);
}
