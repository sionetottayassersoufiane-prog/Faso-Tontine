package demarrage;

import sortie.*;
import sortie.CanalSimule;
import domaine.port.CodeQr;
import domaine.service.*;
import java.nio.file.Path;
import java.util.List;
import javax.sql.DataSource;

public final class Composition {
    private Composition() {
    }

    public static Services construire(DataSource source, Path journalNotifications) {
        Base base = new Base(source);
        base.initialiserSchema();
        HorlogeReglable horloge = new HorlogeReglable();
        List<CanalSimule> canaux = List.of(
                new CanalSimule("SMS", m -> true, horloge, journalNotifications),
                new CanalSimule("WHATSAPP", m -> true, horloge, journalNotifications),
                new CanalSimule("EMAIL", m -> !m.email().isBlank(), horloge, journalNotifications));
        Depots depots = new Depots(new TontinesJdbc(base), new MembresJdbc(base), new ComptesJdbc(base),
                new OperationsJdbc(base), new ToursJdbc(base), new MessagesJdbc(base), base, horloge,
                new JournalOrdreJdbc(base), new RecusJdbc(base));
        HacheurPbkdf2 hacheur = new HacheurPbkdf2();
        ServiceNotifications notifications = new ServiceNotifications(depots, List.copyOf(canaux));
        ServiceRecus recus = new ServiceRecus(depots, new AleaSecurise());
        recus.rattraper();
        CodeQr qr = new QrZxing();
        return new Services(new ServiceAuthentification(depots, hacheur),
                new ServiceTontines(depots, hacheur),
                new ServiceTours(depots, new TirageAleatoire(), notifications),
                new ServiceCotisations(depots, new PaiementSimule(), notifications, recus),
                notifications, horloge, recus, qr, new PdfRecu(qr));
    }
}
