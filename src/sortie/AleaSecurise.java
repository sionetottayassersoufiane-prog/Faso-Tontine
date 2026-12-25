package sortie;

import domaine.port.Alea;
import java.security.SecureRandom;
import java.util.Base64;

public class AleaSecurise implements Alea {
    private static final String ALPHABET = "0123456789ABCDEFGHJKMNPQRSTVWXYZ";

    private final SecureRandom hasard = new SecureRandom();

    @Override
    public String code() {
        StringBuilder code = new StringBuilder("FT");
        for (int i = 0; i < 12; i++) {
            if (i % 4 == 0) {
                code.append('-');
            }
            code.append(ALPHABET.charAt(hasard.nextInt(ALPHABET.length())));
        }
        return code.toString();
    }

    @Override
    public String jeton() {
        byte[] octets = new byte[20];
        hasard.nextBytes(octets);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(octets);
    }
}
