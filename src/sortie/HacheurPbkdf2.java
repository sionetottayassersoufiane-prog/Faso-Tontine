package sortie;

import domaine.port.HacheurPin;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

public class HacheurPbkdf2 implements HacheurPin {
    private static final int ITERATIONS = 120_000;
    private final SecureRandom alea = new SecureRandom();

    @Override
    public String hacher(String pin) {
        byte[] sel = new byte[16];
        alea.nextBytes(sel);
        return Base64.getEncoder().encodeToString(sel) + ":" + Base64.getEncoder().encodeToString(deriver(pin, sel));
    }

    @Override
    public boolean verifier(String pin, String empreinte) {
        String[] parts = empreinte.split(":");
        byte[] attendu = Base64.getDecoder().decode(parts[1]);
        return MessageDigest.isEqual(attendu, deriver(pin, Base64.getDecoder().decode(parts[0])));
    }

    private static byte[] deriver(String pin, byte[] sel) {
        try {
            PBEKeySpec spec = new PBEKeySpec(pin.toCharArray(), sel, ITERATIONS, 256);
            return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).getEncoded();
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException(e);
        }
    }
}
