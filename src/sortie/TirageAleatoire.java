package sortie;

import domaine.port.Tirage;
import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class TirageAleatoire implements Tirage {
    private final SecureRandom alea = new SecureRandom();

    @Override
    public <T> List<T> melanger(List<T> elements) {
        List<T> copie = new ArrayList<>(elements);
        Collections.shuffle(copie, alea);
        return copie;
    }
}
