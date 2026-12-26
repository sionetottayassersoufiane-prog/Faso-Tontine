package entree;

import java.util.Map;

final class Icones {
    private static final Map<String, String> TRACES = Map.ofEntries(
            Map.entry("accueil", "M3 11l9-8 9 8M5 9.5V21h5v-6h4v6h5V9.5"),
            Map.entry("apercu", "M4 4h7v7H4zM13 4h7v4h-7zM13 11h7v9h-7zM4 14h7v6H4z"),
            Map.entry("membres", "M9 11a4 4 0 1 0 0-8 4 4 0 0 0 0 8zM2 21v-1a6 6 0 0 1 14 0v1M17 4a4 4 0 0 1 0 7M18 15a6 6 0 0 1 4 5v1"),
            Map.entry("cotisations", "M3 6h18v13H3zM3 10h18M7 15h4"),
            Map.entry("calendrier", "M4 5h16v16H4zM4 10h16M8 3v4M16 3v4"),
            Map.entry("operations", "M7 4v14M3 14l4 4 4-4M17 20V6M13 10l4-4 4 4"),
            Map.entry("notifications", "M3 5h18v14H3zM3 7l9 7 9-7"),
            Map.entry("moi/recus", "M5 3h14v18l-3.5-2-3.5 2-3.5-2-3.5 2zM9 8h6M9 12h6"),
            Map.entry("verification", "M12 3l8 3v6c0 5-3.5 8-8 9-4.5-1-8-4-8-9V6zM8.5 12l2.5 2.5 4.5-5"),
            Map.entry("verifier", "M12 3l8 3v6c0 5-3.5 8-8 9-4.5-1-8-4-8-9V6zM8.5 12l2.5 2.5 4.5-5"),
            Map.entry("moi", "M12 12a4.5 4.5 0 1 0 0-9 4.5 4.5 0 0 0 0 9zM4 21a8 8 0 0 1 16 0"),
            Map.entry("ussd", "M7 2h10v20H7zM11 18h2"),
            Map.entry("menu", "M4 7h16M4 12h16M4 17h16"));

    private Icones() {
    }

    static String de(String nom) {
        return "<svg class=\"icone\" viewBox=\"0 0 24 24\" aria-hidden=\"true\"><path d=\""
                + TRACES.getOrDefault(nom, "") + "\"/></svg>";
    }
}
