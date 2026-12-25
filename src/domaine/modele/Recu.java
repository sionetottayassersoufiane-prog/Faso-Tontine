package domaine.modele;

import java.time.LocalDateTime;

public record Recu(long id, long operationId, long tontineId, long membreId, TypeOperation nature, long montant,
                   long penaliteDue, String membre, String telephoneMasque, String tontine, int periode, int periodes,
                   String mode, String reference, LocalDateTime paiement, LocalDateTime emission, String code,
                   String jeton) {
    public static final String PREFIXE_QR = "fasotontine:verify:v1:";

    public static String numero(int annee, long operationId) {
        return String.format("FT-%d-%06d", annee, operationId);
    }

    public String numero() {
        return numero(paiement.getYear(), operationId);
    }

    public String contenuQr() {
        return PREFIXE_QR + jeton;
    }

    public boolean mobile() {
        return mode.endsWith("Money");
    }
}
