package tests;

import domaine.modele.*;
import domaine.port.*;
import domaine.service.*;
import java.time.DayOfWeek;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;
import java.util.function.Supplier;

public class Memoire {
    public static class HorlogeFixe implements Horloge {
        public LocalDateTime instant = LocalDateTime.of(2027, 1, 4, 8, 0);

        @Override
        public LocalDateTime maintenant() {
            return instant;
        }

        public void avancer(Duration duree) {
            instant = instant.plus(duree);
        }
    }

    public static class Canal implements Notificateur {
        private final String nom;
        public final List<String> envois = new ArrayList<>();
        public boolean enPanne;

        public Canal(String nom) {
            this.nom = nom;
        }

        @Override
        public String canal() {
            return nom;
        }

        @Override
        public boolean peutJoindre(Membre membre) {
            return !nom.equals("EMAIL") || !membre.email().isBlank();
        }

        @Override
        public boolean envoyer(Membre membre, String texte) {
            if (enPanne) {
                return false;
            }
            envois.add(membre.telephone() + " " + texte);
            return true;
        }
    }

    public final HorlogeFixe horloge = new HorlogeFixe();
    public final Canal sms = new Canal("SMS");
    public final Canal whatsapp = new Canal("WHATSAPP");
    public final Canal email = new Canal("EMAIL");

    public final List<Tontine> tontines = new ArrayList<>();
    public final List<Membre> membres = new ArrayList<>();
    public final Map<String, Compte> comptes = new HashMap<>();
    public final List<Operation> operations = new ArrayList<>();
    public final Map<Long, List<Tour>> tours = new HashMap<>();
    public final List<Message> messages = new ArrayList<>();
    public final List<TraceOrdre> traces = new ArrayList<>();
    public final List<Recu> recusEmis = new ArrayList<>();
    public final List<String> verifications = new ArrayList<>();
    private final List<LocalDateTime> echecs = new ArrayList<>();
    private int suite;

    public final Depots depots = new Depots(new DepotTontines() {
        public Tontine creer(Tontine t) {
            Tontine n = new Tontine(tontines.size() + 1, t.nom(), t.montant(), t.periodicite(), t.maxMembres(),
                    t.dateDebut());
            tontines.add(n);
            return n;
        }

        public Optional<Tontine> trouver(long id) {
            return tontines.stream().filter(t -> t.id() == id).findFirst();
        }

        public List<Tontine> toutes() {
            return List.copyOf(tontines);
        }

        public void verrouiller(long id) {
        }
    }, new DepotMembres() {
        public Membre ajouter(Membre m) {
            Membre n = new Membre(membres.size() + 1, m.tontineId(), m.nom(), m.telephone(), m.role(), m.actif(),
                    m.canal(), m.email(), m.sexe());
            membres.add(n);
            return n;
        }

        public void modifier(Membre m) {
            membres.replaceAll(x -> x.id() == m.id() ? m : x);
        }

        public Optional<Membre> trouver(long id) {
            return membres.stream().filter(m -> m.id() == id).findFirst();
        }

        public List<Membre> deLaTontine(long id) {
            return membres.stream().filter(m -> m.tontineId() == id).toList();
        }

        public List<Membre> parTelephone(String telephone) {
            return membres.stream().filter(m -> m.telephone().equals(telephone)).toList();
        }
    }, new DepotComptes() {
        public Optional<Compte> trouver(String telephone) {
            return Optional.ofNullable(comptes.get(telephone));
        }

        public void enregistrer(Compte c) {
            comptes.put(c.telephone(), c);
        }
    }, new DepotOperations() {
        public Operation ajouter(Operation o) {
            Operation n = new Operation(operations.size() + 1, o.tontineId(), o.membreId(), o.periode(), o.type(),
                    o.montant(), o.date(), o.auteurId(), o.origineId(), o.motif(), o.reference());
            operations.add(n);
            return n;
        }

        public List<Operation> deLaTontine(long id) {
            return operations.stream().filter(o -> o.tontineId() == id).toList();
        }
    }, new DepotTours() {
        public void remplacer(long id, List<Tour> liste) {
            tours.put(id, List.copyOf(liste));
        }

        public List<Tour> deLaTontine(long id) {
            return tours.getOrDefault(id, List.of());
        }
    }, new DepotMessages() {
        public boolean ajouterSiAbsent(Message m) {
            if (messages.stream().anyMatch(x -> x.cle().equals(m.cle()))) {
                return false;
            }
            messages.add(new Message(messages.size() + 1, m.cle(), m.membreId(), m.type(), m.texte(), m.statut(),
                    m.tentatives(), m.canalUtilise(), m.creeLe()));
            return true;
        }

        public List<Message> reserverEnAttente(int limite) {
            return messages.stream().filter(m -> m.statut() == StatutMessage.EN_ATTENTE).limit(limite).toList();
        }

        public void modifier(Message m) {
            messages.replaceAll(x -> x.id() == m.id() ? m : x);
        }

        public List<Message> recents(long id, int limite) {
            return messages.stream().limit(limite).toList();
        }
    }, new Transaction() {
        public <T> T executer(Supplier<T> action) {
            return action.get();
        }
    }, horloge, new JournalOrdre() {
        public void ajouter(TraceOrdre trace) {
            traces.add(trace);
        }

        public List<TraceOrdre> deLaTontine(long id) {
            return traces.stream().filter(t -> t.tontineId() == id).toList();
        }
    }, new DepotRecus() {
        public Recu ajouter(Recu r) {
            Recu n = new Recu(recusEmis.size() + 1, r.operationId(), r.tontineId(), r.membreId(), r.nature(),
                    r.montant(), r.penaliteDue(), r.membre(), r.telephoneMasque(), r.tontine(), r.periode(),
                    r.periodes(), r.mode(), r.reference(), r.paiement(), r.emission(), r.code(), r.jeton());
            recusEmis.add(n);
            return n;
        }

        public Optional<Recu> trouver(long id) {
            return recusEmis.stream().filter(r -> r.id() == id).findFirst();
        }

        public Optional<Recu> parOperation(long operationId) {
            return recusEmis.stream().filter(r -> r.operationId() == operationId).findFirst();
        }

        public Optional<Recu> parCode(String code) {
            return recusEmis.stream().filter(r -> r.code().equals(code)).findFirst();
        }

        public Optional<Recu> parJeton(String jeton) {
            return recusEmis.stream().filter(r -> r.jeton().equals(jeton)).findFirst();
        }

        public List<Recu> duMembre(long membreId) {
            return recusEmis.stream().filter(r -> r.membreId() == membreId).toList();
        }

        public void tracerVerification(long tontineId, long acteurId, Long recuId, String resultat,
                                       LocalDateTime date) {
            verifications.add(resultat);
            if (resultat.equals("INTROUVABLE")) {
                echecs.add(date);
            }
        }

        public int echecsDepuis(long acteurId, LocalDateTime depuis) {
            return (int) echecs.stream().filter(x -> x.isAfter(depuis)).count();
        }
    });

    public final HacheurPin hacheur = new HacheurPin() {
        public String hacher(String pin) {
            return "h:" + pin;
        }

        public boolean verifier(String pin, String empreinte) {
            return empreinte.equals("h:" + pin);
        }
    };

    private final Tirage tirage = new Tirage() {
        public <T> List<T> melanger(List<T> elements) {
            List<T> copie = new ArrayList<>(elements);
            Collections.shuffle(copie, new Random(7));
            return copie;
        }
    };

    public final ServiceAuthentification auth = new ServiceAuthentification(depots, hacheur);
    public final ServiceTontines service = new ServiceTontines(depots, hacheur);
    public final ServiceRecus recus = new ServiceRecus(depots, new Alea() {
        public String code() {
            return ServiceRecus.normaliser(String.format("%012d", ++suite));
        }

        public String jeton() {
            return "jeton" + suite;
        }
    });
    public final ServiceNotifications notifications =
            new ServiceNotifications(depots, List.of(sms, whatsapp, email));
    public final ServiceTours calendrier = new ServiceTours(depots, tirage, notifications);
    public final ServiceCotisations cotisations = new ServiceCotisations(depots,
            (operateur, telephone, montant, reference) -> !telephone.endsWith("9"), notifications, recus);

    public long tontine;
    public long presidente;

    public static Memoire songTaaba() {
        Memoire m = new Memoire();
        m.auth.creerCompte("70000001", "1234");
        LocalDate samedi = m.horloge.instant.toLocalDate().plusDays(5);
        assert samedi.getDayOfWeek() == DayOfWeek.SATURDAY;
        m.tontine = m.service.creer("70000001", "Awa Ouédraogo", Sexe.FEMME, "Song-Taaba", 5000, Periodicite.HEBDOMADAIRE,
                12, samedi).id();
        m.presidente = m.membre("70000001");
        String[] numeros = {"70000002", "70000003", "70000004", "70000005", "70000006", "70000007", "70000008",
                "70000009", "76000010", "76000011", "76000012"};
        for (int i = 0; i < numeros.length; i++) {
            m.service.inscrire(m.tontine, m.presidente, "Membre " + (i + 2), numeros[i], Sexe.FEMME,
                    i == 0 ? Role.TRESORIER : Role.MEMBRE, "1234");
        }
        return m;
    }

    public long membre(String telephone) {
        return membres.stream().filter(x -> x.telephone().equals(telephone)).findFirst().orElseThrow().id();
    }

    public void toutLeMondeCotise(int periode) {
        for (Membre x : List.copyOf(membres)) {
            cotisations.enregistrer(tontine, presidente, x.id(), periode);
        }
    }
}
