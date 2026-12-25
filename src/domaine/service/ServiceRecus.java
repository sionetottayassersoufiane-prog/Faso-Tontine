package domaine.service;

import domaine.modele.*;
import domaine.port.Alea;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

public class ServiceRecus {
    public static final int ESSAIS_MAX = 10;
    private static final int FENETRE_MINUTES = 10;

    private final Depots d;
    private final Alea alea;

    public ServiceRecus(Depots d, Alea alea) {
        this.d = d;
        this.alea = alea;
    }

    public Recu emettre(Operation operation) {
        return d.transaction().executer(() -> d.recus().parOperation(operation.id())
                .orElseGet(() -> d.recus().ajouter(preparer(operation))));
    }

    public int rattraper() {
        int emis = 0;
        for (Tontine t : d.tontines().toutes()) {
            emis += d.transaction().executer(() -> {
                d.tontines().verrouiller(t.id());
                List<Operation> manquantes = d.operations().deLaTontine(t.id()).stream()
                        .filter(o -> ouvreDroitAUnRecu(o) && d.recus().parOperation(o.id()).isEmpty())
                        .toList();
                manquantes.forEach(this::emettre);
                return manquantes.size();
            });
        }
        return emis;
    }

    public List<RecuConsulte> mesRecus(long tontineId, long membreId) {
        Gardien.acteur(d, tontineId, membreId);
        return d.recus().duMembre(membreId).stream().map(this::consulte).toList();
    }

    public RecuConsulte consulter(long tontineId, long acteurId, long recuId) {
        Membre acteur = Gardien.acteur(d, tontineId, acteurId);
        return d.recus().trouver(recuId)
                .filter(r -> r.tontineId() == tontineId
                        && (r.membreId() == acteur.id() || acteur.role() == Role.PRESIDENTE))
                .map(this::consulte)
                .orElseThrow(() -> new AccesRefuse("RG09", "Ce reçu ne vous est pas accessible."));
    }

    public Optional<Recu> deLOperation(long operationId) {
        return d.recus().parOperation(operationId);
    }

    public Optional<RecuConsulte> verifier(long tontineId, long acteurId, String saisie) {
        return d.transaction().executer(() -> {
            d.tontines().verrouiller(tontineId);
            Gardien.presidente(d, tontineId, acteurId);
            LocalDateTime maintenant = d.horloge().maintenant();
            if (d.recus().echecsDepuis(acteurId, maintenant.minusMinutes(FENETRE_MINUTES)) >= ESSAIS_MAX) {
                throw new RegleViolee("F4", "Trop d'essais infructueux. Réessayez dans dix minutes.");
            }
            Optional<Recu> trouve = chercher(saisie == null ? "" : saisie.trim())
                    .filter(r -> r.tontineId() == tontineId);
            Optional<RecuConsulte> resultat = trouve.map(this::consulte);
            String issue = resultat.map(r -> r.annule() ? "ANNULE" : "CONFIRME").orElse("INTROUVABLE");
            d.recus().tracerVerification(tontineId, acteurId, trouve.map(Recu::id).orElse(null), issue, maintenant);
            return resultat;
        });
    }

    public static String normaliser(String saisie) {
        String brut = saisie.toUpperCase(Locale.ROOT).replaceAll("[^0-9A-Z]", "");
        if (brut.startsWith("FT")) {
            brut = brut.substring(2);
        }
        brut = brut.replace('O', '0').replace('I', '1').replace('L', '1');
        return brut.length() == 12
                ? "FT-" + brut.substring(0, 4) + "-" + brut.substring(4, 8) + "-" + brut.substring(8)
                : "";
    }

    private Optional<Recu> chercher(String saisie) {
        if (saisie.startsWith(Recu.PREFIXE_QR)) {
            return d.recus().parJeton(saisie.substring(Recu.PREFIXE_QR.length()));
        }
        return d.recus().parCode(normaliser(saisie));
    }

    private RecuConsulte consulte(Recu recu) {
        boolean annule = d.operations().deLaTontine(recu.tontineId()).stream()
                .anyMatch(o -> o.type() == TypeOperation.CORRECTION && o.origineId() != null
                        && o.origineId() == recu.operationId());
        return new RecuConsulte(recu, annule);
    }

    private static boolean ouvreDroitAUnRecu(Operation o) {
        return o.type() == TypeOperation.COTISATION || o.type() == TypeOperation.REGLEMENT_PENALITE;
    }

    private Recu preparer(Operation o) {
        Tontine t = Gardien.tontine(d, o.tontineId());
        Membre m = Gardien.membreDe(d, o.tontineId(), o.membreId());
        boolean cotisation = o.type() == TypeOperation.COTISATION;
        long penaliteDue = !cotisation ? 0 : d.operations().deLaTontine(t.id()).stream()
                .filter(x -> x.type() == TypeOperation.PENALITE && x.origineId() != null && x.origineId() == o.id())
                .mapToLong(Operation::montant).sum();
        String telephone = m.telephone();
        String masque = telephone.substring(0, 2) + " •• •• " + telephone.substring(6);
        String reference = o.reference() == null ? "" : o.reference().replace(telephone, "••••" + telephone.substring(6));
        String mode = cotisation && !o.motif().isBlank() ? o.motif() : "Non renseigné";
        return new Recu(0, o.id(), t.id(), m.id(), o.type(), o.montant(), penaliteDue, m.nom(), masque, t.nom(),
                o.periode(), d.tours().deLaTontine(t.id()).size(), mode, reference, o.date(),
                d.horloge().maintenant(), alea.code(), alea.jeton());
    }
}
