package sortie;

import domaine.modele.Compte;
import domaine.port.DepotComptes;
import java.time.LocalDateTime;
import java.util.Optional;

public class ComptesJdbc implements DepotComptes {
    private final Base base;

    public ComptesJdbc(Base base) {
        this.base = base;
    }

    @Override
    public Optional<Compte> trouver(String telephone) {
        return base.un("SELECT * FROM comptes WHERE telephone = ? FOR UPDATE",
                r -> new Compte(r.getString("telephone"), r.getString("empreinte_pin"), r.getInt("echecs"),
                        r.getObject("bloque_jusqua", LocalDateTime.class)),
                telephone);
    }

    @Override
    public void enregistrer(Compte c) {
        base.modifier("INSERT INTO comptes (telephone, empreinte_pin, echecs, bloque_jusqua) VALUES (?, ?, ?, ?) "
                        + "ON CONFLICT (telephone) DO UPDATE SET empreinte_pin = EXCLUDED.empreinte_pin, "
                        + "echecs = EXCLUDED.echecs, bloque_jusqua = EXCLUDED.bloque_jusqua",
                c.telephone(), c.empreintePin(), c.echecs(), c.bloqueJusqua());
    }
}
