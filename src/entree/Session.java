package entree;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class Session {
    private final Map<String, Object> valeurs = new ConcurrentHashMap<>();
    private final String csrf = UUID.randomUUID().toString();
    private volatile Instant vue = Instant.now();

    public String csrf() {
        return csrf;
    }

    @SuppressWarnings("unchecked")
    public <T> T lire(String cle) {
        return (T) valeurs.get(cle);
    }

    @SuppressWarnings("unchecked")
    public <T> T retirer(String cle) {
        return (T) valeurs.remove(cle);
    }

    public void ecrire(String cle, Object valeur) {
        valeurs.put(cle, valeur);
    }

    Instant vue() {
        return vue;
    }

    void toucher() {
        vue = Instant.now();
    }
}
