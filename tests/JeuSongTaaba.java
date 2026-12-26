package tests;

import demarrage.Services;
import domaine.modele.*;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.temporal.TemporalAdjusters;
import java.util.List;

public final class JeuSongTaaba {
    public static final String PIN = "1234";

    private static final List<String[]> MEMBRES = List.of(
            new String[]{"Mariam Sawadogo", "70000002"}, new String[]{"Issouf Kaboré", "70000003"},
            new String[]{"Aminata Traoré", "70000004"}, new String[]{"Salif Compaoré", "70000005"},
            new String[]{"Fatimata Zongo", "70000006"}, new String[]{"Boukary Ouédraogo", "70000007"},
            new String[]{"Rasmata Nikiéma", "70000008"}, new String[]{"Adama Sanou", "70000009"},
            new String[]{"Habibou Diallo", "76000010"}, new String[]{"Pauline Kaboré", "76000011"},
            new String[]{"Ousmane Tiendrébéogo", "76000012"});

    private static final List<String> HOMMES = List.of("70000003", "70000005", "70000007", "70000009",
            "76000012");

    private JeuSongTaaba() {
    }

    public static void charger(Services s) {
        if (!s.tontines().adhesions("70000001").isEmpty()) {
            return;
        }
        s.auth().creerCompte("70000001", PIN);
        LocalDate samedi = s.horloge().maintenant().toLocalDate()
                .with(TemporalAdjusters.next(DayOfWeek.SATURDAY));
        Tontine t = s.tontines().creer("70000001", "Awa Ouédraogo", Sexe.FEMME, "Song-Taaba", 5000,
                Periodicite.HEBDOMADAIRE, 12, samedi);
        long awa = s.tontines().adhesions("70000001").get(0).id();
        for (String[] m : MEMBRES) {
            Role role = m[1].equals("70000002") ? Role.TRESORIER : Role.MEMBRE;
            Sexe sexe = HOMMES.contains(m[1]) ? Sexe.HOMME : Sexe.FEMME;
            s.tontines().inscrire(t.id(), awa, m[0], m[1], sexe, role, PIN);
        }
        s.tours().tirerAuSort(t.id(), awa);
    }
}
