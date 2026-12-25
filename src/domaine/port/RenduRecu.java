package domaine.port;

import domaine.modele.RecuConsulte;

public interface RenduRecu {
    byte[] pdf(RecuConsulte recu);
}
