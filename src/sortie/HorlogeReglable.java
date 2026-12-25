package sortie;

import domaine.port.Horloge;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.ZoneId;

public class HorlogeReglable implements Horloge {
    private static final ZoneId OUAGA = ZoneId.of("Africa/Ouagadougou");
    private volatile Duration decalage = Duration.ZERO;

    @Override
    public LocalDateTime maintenant() {
        return LocalDateTime.now(OUAGA).plus(decalage).withNano(0);
    }

    public void regler(LocalDateTime instant) {
        decalage = Duration.between(LocalDateTime.now(OUAGA), instant);
    }

    public void avancer(Duration duree) {
        decalage = decalage.plus(duree);
    }
}
