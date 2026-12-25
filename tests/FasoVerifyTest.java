package tests;

import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

import domaine.modele.*;
import java.util.List;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import javax.imageio.ImageIO;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.rendering.PDFRenderer;
import org.apache.pdfbox.text.PDFTextStripper;
import org.junit.jupiter.api.Test;
import sortie.AleaSecurise;
import sortie.PdfRecu;
import sortie.QrZxing;

class FasoVerifyTest {
    private final Memoire m = Memoire.songTaaba();

    private long ouvrirCycle() {
        m.calendrier.tirerAuSort(m.tontine, m.presidente);
        return m.membre("70000005");
    }

    @Test
    void chaqueCotisationProduitUnSeulRecu() {
        long salif = ouvrirCycle();
        Operation o = m.cotisations.enregistrer(m.tontine, m.presidente, salif, 1);
        assertEquals(1, m.recusEmis.size());
        assertEquals(m.recus.emettre(o), m.recus.emettre(o));
        assertEquals(1, m.recusEmis.size());
        Recu r = m.recusEmis.get(0);
        assertEquals(5000, r.montant());
        assertEquals("Espèces", r.mode());
        assertFalse(r.telephoneMasque().contains("70000005"));
    }

    @Test
    void unPaiementRefuseNeProduitAucunRecu() {
        ouvrirCycle();
        long adama = m.membre("70000009");
        assertThrows(RegleViolee.class, () -> m.cotisations.payerParMobile(m.tontine, adama, 1, "ORANGE"));
        assertTrue(m.recusEmis.isEmpty());
    }

    @Test
    void lePaiementMobileMasqueLeNumeroDansLaReference() {
        long salif = ouvrirCycle();
        m.cotisations.payerParMobile(m.tontine, salif, 1, "ORANGE");
        Recu r = m.recusEmis.get(0);
        assertTrue(r.mobile());
        assertFalse(r.reference().contains("70000005"));
    }

    @Test
    void uneCorrectionAnnuleLeRecuSansLeModifier() {
        long salif = ouvrirCycle();
        Operation o = m.cotisations.enregistrer(m.tontine, m.presidente, salif, 1);
        Recu avant = m.recusEmis.get(0);
        m.cotisations.corriger(m.tontine, m.presidente, o.id(), "Erreur de saisie");
        RecuConsulte apres = m.recus.verifier(m.tontine, m.presidente, avant.code()).orElseThrow();
        assertTrue(apres.annule());
        assertEquals(avant, apres.recu());
    }

    @Test
    void seuleLaPresidenceVerifieEtSeulLeProprietaireConsulte() {
        long salif = ouvrirCycle();
        m.cotisations.enregistrer(m.tontine, m.presidente, salif, 1);
        Recu r = m.recusEmis.get(0);
        assertThrows(AccesRefuse.class, () -> m.recus.verifier(m.tontine, m.membre("70000002"), r.code()));
        assertThrows(AccesRefuse.class, () -> m.recus.consulter(m.tontine, m.membre("70000002"), r.id()));
        assertThrows(AccesRefuse.class, () -> m.recus.consulter(m.tontine, m.membre("70000003"), r.id()));
        assertFalse(m.recus.consulter(m.tontine, salif, r.id()).annule());
        assertFalse(m.recus.consulter(m.tontine, m.presidente, r.id()).annule());
    }

    @Test
    void leCodeSeSaisitSansTiretsNiMajusculesEtLesEssaisSontLimites() {
        long salif = ouvrirCycle();
        m.cotisations.enregistrer(m.tontine, m.presidente, salif, 1);
        String code = m.recusEmis.get(0).code();
        assertTrue(m.recus.verifier(m.tontine, m.presidente, code.replace("-", "").toLowerCase()).isPresent());
        assertTrue(m.recus.verifier(m.tontine, m.presidente, m.recusEmis.get(0).contenuQr()).isPresent());
        for (int i = 0; i < 10; i++) {
            assertTrue(m.recus.verifier(m.tontine, m.presidente, "FT-ZZZZ-ZZZZ-ZZZZ").isEmpty());
        }
        assertThrows(RegleViolee.class, () -> m.recus.verifier(m.tontine, m.presidente, code));
    }

    @Test
    void lesCodesSontLongsEtDistincts() {
        AleaSecurise alea = new AleaSecurise();
        String code = alea.code();
        assertTrue(code.matches("FT-[0-9A-Z]{4}-[0-9A-Z]{4}-[0-9A-Z]{4}"), code);
        assertNotEquals(code, alea.code());
        assertTrue(alea.jeton().length() >= 22);
    }

    @Test
    void leQrCodeGenereEstLisibleIndependammentDuPdf() throws Exception {
        String contenu = "FASOTONTINE|FT-TEST-1234";
        QrZxing qr = new QrZxing();
        boolean[][] matrice = qr.matrice(contenu);
        int module = 8;
        BufferedImage image = new BufferedImage(matrice.length * module, matrice.length * module,
                BufferedImage.TYPE_INT_RGB);
        Graphics2D dessin = image.createGraphics();
        dessin.setColor(java.awt.Color.WHITE);
        dessin.fillRect(0, 0, image.getWidth(), image.getHeight());
        dessin.setColor(java.awt.Color.BLACK);
        for (int y = 0; y < matrice.length; y++) {
            for (int x = 0; x < matrice[y].length; x++) {
                if (matrice[y][x]) {
                    dessin.fillRect(x * module, y * module, module, module);
                }
            }
        }
        dessin.dispose();
        ByteArrayOutputStream png = new ByteArrayOutputStream();
        ImageIO.write(image, "png", png);
        assertEquals(contenu, qr.lire(png.toByteArray()).orElseThrow());
    }

    @Test
    void lePdfEstUnA5DontLeQrSeRelit() throws Exception {
        assumeTrue(getClass().getResource("/polices/DejaVuSans.ttf") != null
                        && getClass().getResource("/polices/DejaVuSans-Bold.ttf") != null,
                "PDF non testable : les deux polices DejaVu attendues par PdfRecu sont absentes du dépôt.");
        long salif = ouvrirCycle();
        m.cotisations.enregistrer(m.tontine, m.presidente, salif, 1);
        Recu r = m.recusEmis.get(0);
        QrZxing qr = new QrZxing();
        byte[] pdf = new PdfRecu(qr).pdf(new RecuConsulte(r, false));
        try (PDDocument document = PDDocument.load(pdf)) {
            assertEquals(1, document.getNumberOfPages());
            assertEquals(420, Math.round(document.getPage(0).getMediaBox().getWidth()));
            String texte = new PDFTextStripper().getText(document);
            assertTrue(texte.contains(r.numero()));
            assertTrue(texte.contains(r.code()));
            assertFalse(texte.contains("70000005"));
            java.io.ByteArrayOutputStream image = new java.io.ByteArrayOutputStream();
            javax.imageio.ImageIO.write(new PDFRenderer(document).renderImageWithDPI(0, 150), "png", image);
            assertEquals(List.of(r.contenuQr()), qr.lire(image.toByteArray()).stream().toList());
        }
    }
}
