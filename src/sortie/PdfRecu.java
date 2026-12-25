package sortie;

import domaine.modele.Recu;
import domaine.modele.RecuConsulte;
import domaine.modele.TypeOperation;
import domaine.port.CodeQr;
import domaine.port.RenduRecu;
import java.awt.Color;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.text.NumberFormat;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.common.PDRectangle;
import org.apache.pdfbox.pdmodel.font.PDFont;
import org.apache.pdfbox.pdmodel.font.PDType0Font;
import org.apache.pdfbox.pdmodel.graphics.image.PDImageXObject;

public class PdfRecu implements RenduRecu {
    private static final Color NUIT = new Color(0x071D3E);
    private static final Color BLEU = new Color(0x0757E5);
    private static final Color PALE = new Color(0xE0F2FE);
    private static final Color CIEL = new Color(0x38BDF8);
    private static final Color GRIS = new Color(0x52657B);
    private static final Color BORD = new Color(0xDCE7F2);
    private static final Color VERT = new Color(0x087A42);
    private static final Color VERT_PALE = new Color(0xDFF5E8);
    private static final Color ROUGE = new Color(0xB42318);
    private static final Color ROUGE_PALE = new Color(0xFCE4E2);
    private static final DateTimeFormatter INSTANT = DateTimeFormatter.ofPattern("dd/MM/yyyy 'à' HH:mm");
    private static final DateTimeFormatter JOUR = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final float LARGEUR = PDRectangle.A5.getWidth();
    private static final float MARGE = 26;

    private final CodeQr qr;

    public PdfRecu(CodeQr qr) {
        this.qr = qr;
    }

    @Override
    public byte[] pdf(RecuConsulte consulte) {
        try (PDDocument document = new PDDocument(); ByteArrayOutputStream sortie = new ByteArrayOutputStream()) {
            PDPage page = new PDPage(PDRectangle.A5);
            document.addPage(page);
            document.getDocumentInformation().setTitle("Reçu " + consulte.recu().numero());
            PDFont normal = police(document, "DejaVuSans.ttf");
            PDFont gras = police(document, "DejaVuSans-Bold.ttf");
            PDImageXObject logo = PDImageXObject.createFromByteArray(document, ressource("/logo.png"), "logo");
            try (PDPageContentStream flux = new PDPageContentStream(document, page)) {
                new Dessin(flux, normal, gras).recu(consulte, logo, qr.matrice(consulte.recu().contenuQr()));
            }
            document.save(sortie);
            return sortie.toByteArray();
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    private static PDFont police(PDDocument document, String nom) throws IOException {
        try (InputStream flux = PdfRecu.class.getResourceAsStream("/polices/" + nom)) {
            return PDType0Font.load(document, flux);
        }
    }

    private static byte[] ressource(String nom) throws IOException {
        try (InputStream flux = PdfRecu.class.getResourceAsStream(nom)) {
            return flux.readAllBytes();
        }
    }

    private static String fcfa(long montant) {
        return NumberFormat.getIntegerInstance(Locale.FRANCE).format(montant).replace('\u202f', ' ') + " FCFA";
    }

    private static final class Dessin {
        private final PDPageContentStream flux;
        private final PDFont normal;
        private final PDFont gras;

        private Dessin(PDPageContentStream flux, PDFont normal, PDFont gras) {
            this.flux = flux;
            this.normal = normal;
            this.gras = gras;
        }

        void recu(RecuConsulte consulte, PDImageXObject logo, boolean[][] matrice) throws IOException {
            Recu r = consulte.recu();
            boolean cotisation = r.nature() == TypeOperation.COTISATION;
            vagues();
            flux.drawImage(logo, MARGE, 533, 144, 45);
            droite(gras, 8, NUIT, LARGEUR - MARGE, 562, "Gestion de tontines");
            droite(normal, 8, GRIS, LARGEUR - MARGE, 550, "au Burkina Faso");

            centre(gras, 21, NUIT, LARGEUR / 2, 500, "REÇU DE PAIEMENT");
            centre(normal, 8.5f, GRIS, LARGEUR / 2, 486,
                    cotisation ? "COTISATION DE TONTINE" : "RÈGLEMENT DE PÉNALITÉ");

            boolean annule = consulte.annule();
            boite(70, 455, LARGEUR - 140, 22, annule ? ROUGE_PALE : VERT_PALE, annule ? ROUGE : VERT, 11);
            centre(gras, 10.5f, annule ? ROUGE : VERT, LARGEUR / 2, 462,
                    annule ? "ANNULÉ / CORRIGÉ" : "Paiement enregistré");

            float demi = (LARGEUR - 2 * MARGE - 10) / 2;
            boite(MARGE, 390, demi, 56, Color.WHITE, BORD, 8);
            texte(normal, 7, GRIS, MARGE + 10, 434, "Membre");
            ajuste(gras, 10, NUIT, MARGE + 10, 420, demi - 20, r.membre());
            texte(normal, 7.5f, GRIS, MARGE + 10, 408, String.format("MB-%04d", r.membreId()));
            texte(normal, 7.5f, GRIS, MARGE + 10, 397, "Tél. " + r.telephoneMasque());
            float x2 = MARGE + demi + 10;
            boite(x2, 390, demi, 56, Color.WHITE, BORD, 8);
            texte(normal, 7, GRIS, x2 + 10, 434, "Tontine");
            ajuste(gras, 10, NUIT, x2 + 10, 420, demi - 20, r.tontine());
            texte(normal, 7.5f, GRIS, x2 + 10, 408, String.format("TT-%04d", r.tontineId()));
            texte(normal, 7.5f, GRIS, x2 + 10, 397, "Période " + r.periode() + " sur " + r.periodes());

            float large = 228;
            boite(MARGE, 118, large, 262, Color.WHITE, BORD, 10);
            bandeau(MARGE + 8, 357, 150, "Détails du paiement");
            float y = 341;
            y = ligne(y, large, "Cotisation", fcfa(cotisation ? r.montant() : 0));
            y = ligne(y, large, "Pénalité réglée", fcfa(cotisation ? 0 : r.montant()));
            boite(MARGE + 5, y - 7, large - 10, 22, PALE, PALE, 6);
            texte(gras, 8.5f, NUIT, MARGE + 11, y, "Total payé");
            droite(gras, 12, BLEU, MARGE + large - 11, y - 1, fcfa(r.montant()));
            y -= 24;
            if (r.penaliteDue() > 0) {
                texte(normal, 7, ROUGE, MARGE + 11, y + 3, "Pénalité due, non incluse : " + fcfa(r.penaliteDue()));
                y -= 14;
            }
            y = ligne(y, large, "Mode de paiement", r.mode());
            y = ligne(y, large, "Référence", r.reference().isEmpty() ? "Sans référence" : r.reference());
            y = ligne(y, large, "Date et heure", r.paiement().format(INSTANT));
            y = ligne(y, large, "N° du reçu", r.numero());
            ligne(y, large, "Statut", annule ? "Annulé" : "Confirmé");

            float gauche = MARGE + large + 10;
            float colonne = LARGEUR - MARGE - gauche;
            float milieu = gauche + colonne / 2;
            boite(gauche, 118, colonne, 262, Color.WHITE, BORD, 10);
            bandeau(gauche + 8, 357, colonne - 16, "Vérification");
            qr(matrice, gauche + 9, 231, colonne - 18);
            centre(normal, 7, GRIS, milieu, 219, "Scannez ce QR code dans");
            centre(normal, 7, GRIS, milieu, 209, "FasoTontine, rubrique");
            centre(gras, 7, NUIT, milieu, 199, "Vérifier un paiement");
            centre(normal, 7, GRIS, milieu, 180, "ou saisissez le code");
            boite(gauche + 6, 146, colonne - 12, 26, PALE, CIEL, 6);
            float taille = 10;
            while (mesure(gras, taille, r.code()) > colonne - 18) {
                taille -= 0.25f;
            }
            centre(gras, taille, NUIT, milieu, 155, r.code());

            String contexte = r.mobile() ? "Paiement simulé : aucun argent réel n'a été débité."
                    : "Encaissement déclaré par le bureau de la tontine.";
            centre(gras, 8, r.mobile() ? ROUGE : NUIT, LARGEUR / 2, 98, contexte);
            centre(normal, 7, GRIS, LARGEUR / 2, 84, "La vérification compare ce reçu aux données du serveur.");
            centre(normal, 7, GRIS, LARGEUR / 2, 73, "Reçu émis le " + r.emission().format(JOUR)
                    + " · Épargnez ensemble, réalisez plus grand.");
        }

        private void vagues() throws IOException {
            flux.setNonStrokingColor(PALE);
            flux.moveTo(0, 595.3f);
            flux.lineTo(LARGEUR, 595.3f);
            flux.lineTo(LARGEUR, 540);
            flux.curveTo(300, 505, 170, 560, 0, 522);
            flux.fill();
            flux.setNonStrokingColor(PALE);
            flux.moveTo(0, 0);
            flux.lineTo(0, 45);
            flux.curveTo(120, 72, 270, 22, LARGEUR, 55);
            flux.lineTo(LARGEUR, 0);
            flux.fill();
            flux.setNonStrokingColor(BLEU);
            flux.moveTo(0, 0);
            flux.lineTo(0, 22);
            flux.curveTo(150, 48, 260, 0, LARGEUR, 30);
            flux.lineTo(LARGEUR, 0);
            flux.fill();
        }

        private float ligne(float y, float large, String libelle, String valeur) throws IOException {
            texte(normal, 7.5f, GRIS, MARGE + 11, y, libelle);
            float place = large - 22 - mesure(normal, 7.5f, libelle) - 8;
            float taille = 8;
            while (taille > 5 && mesure(gras, taille, valeur) > place) {
                taille -= 0.25f;
            }
            droite(gras, taille, NUIT, MARGE + large - 11, y, valeur);
            flux.setStrokingColor(BORD);
            flux.setLineWidth(0.6f);
            flux.moveTo(MARGE + 11, y - 7);
            flux.lineTo(MARGE + large - 11, y - 7);
            flux.stroke();
            return y - 20;
        }

        private void bandeau(float x, float y, float largeur, String titre) throws IOException {
            boite(x, y, largeur, 17, BLEU, BLEU, 8);
            centre(gras, 8, Color.WHITE, x + largeur / 2, y + 5.5f, titre);
        }

        private void qr(boolean[][] matrice, float x, float y, float cote) throws IOException {
            float module = cote / matrice.length;
            flux.setNonStrokingColor(Color.WHITE);
            flux.addRect(x, y, cote, cote);
            flux.fill();
            flux.setNonStrokingColor(Color.BLACK);
            for (int ligne = 0; ligne < matrice.length; ligne++) {
                for (int colonne = 0; colonne < matrice.length; colonne++) {
                    if (matrice[ligne][colonne]) {
                        flux.addRect(x + colonne * module, y + cote - (ligne + 1) * module, module, module);
                    }
                }
            }
            flux.fill();
        }

        private void boite(float x, float y, float l, float h, Color fond, Color bord, float rayon)
                throws IOException {
            float c = rayon * 0.45f;
            flux.setNonStrokingColor(fond);
            flux.setStrokingColor(bord);
            flux.setLineWidth(0.8f);
            flux.moveTo(x + rayon, y);
            flux.lineTo(x + l - rayon, y);
            flux.curveTo(x + l - c, y, x + l, y + c, x + l, y + rayon);
            flux.lineTo(x + l, y + h - rayon);
            flux.curveTo(x + l, y + h - c, x + l - c, y + h, x + l - rayon, y + h);
            flux.lineTo(x + rayon, y + h);
            flux.curveTo(x + c, y + h, x, y + h - c, x, y + h - rayon);
            flux.lineTo(x, y + rayon);
            flux.curveTo(x, y + c, x + c, y, x + rayon, y);
            flux.closePath();
            flux.fillAndStroke();
        }

        private String lisible(PDFont police, String valeur) {
            StringBuilder sortie = new StringBuilder();
            valeur.codePoints().forEach(c -> {
                String lettre = new String(Character.toChars(c));
                try {
                    police.encode(lettre);
                    sortie.append(lettre);
                } catch (IOException | IllegalArgumentException e) {
                    sortie.append('?');
                }
            });
            return sortie.toString();
        }

        private float mesure(PDFont police, float taille, String valeur) throws IOException {
            return police.getStringWidth(lisible(police, valeur)) / 1000 * taille;
        }

        private void texte(PDFont police, float taille, Color couleur, float x, float y, String valeur)
                throws IOException {
            flux.beginText();
            flux.setFont(police, taille);
            flux.setNonStrokingColor(couleur);
            flux.newLineAtOffset(x, y);
            flux.showText(lisible(police, valeur));
            flux.endText();
        }

        private void ajuste(PDFont police, float taille, Color couleur, float x, float y, float place, String valeur)
                throws IOException {
            float t = taille;
            while (t > 5 && mesure(police, t, valeur) > place) {
                t -= 0.25f;
            }
            texte(police, t, couleur, x, y, valeur);
        }

        private void centre(PDFont police, float taille, Color couleur, float x, float y, String valeur)
                throws IOException {
            texte(police, taille, couleur, x - mesure(police, taille, valeur) / 2, y, valeur);
        }

        private void droite(PDFont police, float taille, Color couleur, float x, float y, String valeur)
                throws IOException {
            texte(police, taille, couleur, x - mesure(police, taille, valeur), y, valeur);
        }
    }
}
