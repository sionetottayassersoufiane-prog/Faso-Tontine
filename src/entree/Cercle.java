package entree;

import static entree.Html.*;

import domaine.modele.EtatPeriode;
import domaine.modele.LigneEtat;
import java.util.Locale;

final class Cercle {
    private static final int CENTRE = 300;
    private static final int RAYON = 225;

    private Cercle() {
    }

    static String dessiner(EtatPeriode etat, long beneficiaire) {
        int total = etat.lignes().size();
        StringBuilder svg = new StringBuilder("<svg class=\"cercle\" viewBox=\"0 0 600 600\" role=\"img\" "
                + "aria-label=\"Cercle des membres de la période " + etat.periode() + "\">"
                + "<circle class=\"piste\" cx=\"300\" cy=\"300\" r=\"225\"/>");
        int taille = total <= 16 ? 34 : total <= 40 ? 20 : 9;
        for (int i = 0; i < total; i++) {
            LigneEtat ligne = etat.lignes().get(i);
            double angle = 2 * Math.PI * i / total - Math.PI / 2;
            String x = String.format(Locale.ROOT, "%.1f", CENTRE + RAYON * Math.cos(angle));
            String y = String.format(Locale.ROOT, "%.1f", CENTRE + RAYON * Math.sin(angle));
            boolean tour = ligne.membre().id() == beneficiaire;
            svg.append("<g class=\"noeud ").append(ligne.statut().name().toLowerCase(Locale.ROOT))
                    .append(tour ? " tour" : "").append("\"><title>")
                    .append(e(ligne.membre().nom() + " : " + ligne.statut().libelle()
                            + (tour ? " (reçoit la cagnotte)" : "")))
                    .append("</title><circle cx=\"").append(x).append("\" cy=\"").append(y).append("\" r=\"")
                    .append(tour ? taille + 8 : taille).append("\"/>");
            if (total <= 40) {
                svg.append("<text x=\"").append(x).append("\" y=\"").append(y).append("\">")
                        .append(e(initiales(ligne.membre().nom()))).append("</text>");
            }
            svg.append("</g>");
        }
        return svg.append("<text class=\"petit\" x=\"300\" y=\"262\">Collecté</text>")
                .append("<text class=\"grand\" x=\"300\" y=\"306\">").append(e(fcfa(etat.collecte()))).append("</text>")
                .append("<text class=\"petit\" x=\"300\" y=\"350\">sur ").append(e(fcfa(etat.attendu())))
                .append("</text></svg>").toString();
    }
}
