package demarrage;

import sortie.HorlogeReglable;
import domaine.port.CodeQr;
import domaine.port.RenduRecu;
import domaine.service.*;

public record Services(ServiceAuthentification auth, ServiceTontines tontines, ServiceTours tours,
                       ServiceCotisations cotisations, ServiceNotifications notifications,
                       HorlogeReglable horloge, ServiceRecus recus, CodeQr qr, RenduRecu rendu) {
}
