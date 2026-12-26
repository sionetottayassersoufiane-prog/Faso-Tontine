package domaine.port;

import domaine.modele.Membre;

public interface Notificateur {
    String canal();

    boolean peutJoindre(Membre membre);

    boolean envoyer(Membre membre, String texte);
}
