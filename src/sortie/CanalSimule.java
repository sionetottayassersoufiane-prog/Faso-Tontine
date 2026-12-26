package sortie;

import domaine.modele.Membre;
import domaine.port.Horloge;
import domaine.port.Notificateur;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.time.format.DateTimeFormatter;
import java.util.function.Predicate;

public class CanalSimule implements Notificateur {
    private static final DateTimeFormatter FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss");

    private final String canal;
    private final Predicate<Membre> joignable;
    private final Horloge horloge;
    private final Path journal;
    private volatile boolean enPanne;

    public CanalSimule(String canal, Predicate<Membre> joignable, Horloge horloge, Path journal) {
        this.canal = canal;
        this.joignable = joignable;
        this.horloge = horloge;
        this.journal = journal;
    }

    @Override
    public String canal() {
        return canal;
    }

    @Override
    public boolean peutJoindre(Membre membre) {
        return joignable.test(membre);
    }

    @Override
    public boolean envoyer(Membre membre, String texte) {
        if (enPanne) {
            return false;
        }
        String destinataire = canal.equals("EMAIL") ? membre.email() : membre.telephone();
        String ligne = horloge.maintenant().format(FORMAT) + " | " + canal + " | " + destinataire + " | " + texte;
        ecrire(ligne);
        return true;
    }

    public boolean enPanne() {
        return enPanne;
    }

    public void basculerPanne() {
        enPanne = !enPanne;
    }

    private synchronized void ecrire(String ligne) {
        System.out.println(ligne);
        try {
            Files.writeString(journal, ligne + System.lineSeparator(), StandardCharsets.UTF_8,
                    StandardOpenOption.CREATE, StandardOpenOption.APPEND);
        } catch (IOException e) {
            throw new IllegalStateException("Journal des notifications inaccessible", e);
        }
    }
}
