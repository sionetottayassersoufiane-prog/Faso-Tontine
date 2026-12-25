package sortie;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.BinaryBitmap;
import com.google.zxing.DecodeHintType;
import com.google.zxing.EncodeHintType;
import com.google.zxing.RGBLuminanceSource;
import com.google.zxing.ReaderException;
import com.google.zxing.WriterException;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.common.HybridBinarizer;
import com.google.zxing.qrcode.QRCodeReader;
import com.google.zxing.qrcode.QRCodeWriter;
import com.google.zxing.qrcode.decoder.ErrorCorrectionLevel;
import domaine.port.CodeQr;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.util.Iterator;
import java.util.Map;
import java.util.Optional;
import javax.imageio.ImageIO;
import javax.imageio.ImageReadParam;
import javax.imageio.ImageReader;
import javax.imageio.stream.ImageInputStream;

public class QrZxing implements CodeQr {
    private static final long PIXELS_MAX = 60_000_000L;
    private static final int COTE_LECTURE = 2000;

    @Override
    public boolean[][] matrice(String contenu) {
        try {
            BitMatrix bits = new QRCodeWriter().encode(contenu, BarcodeFormat.QR_CODE, 0, 0,
                    Map.of(EncodeHintType.ERROR_CORRECTION, ErrorCorrectionLevel.M, EncodeHintType.MARGIN, 4));
            boolean[][] matrice = new boolean[bits.getHeight()][bits.getWidth()];
            for (int y = 0; y < bits.getHeight(); y++) {
                for (int x = 0; x < bits.getWidth(); x++) {
                    matrice[y][x] = bits.get(x, y);
                }
            }
            return matrice;
        } catch (WriterException e) {
            throw new IllegalStateException(e);
        }
    }

    @Override
    public Optional<String> lire(byte[] image) {
        try {
            BufferedImage photo = charger(image);
            if (photo == null) {
                return Optional.empty();
            }
            for (int cote : new int[]{COTE_LECTURE, 1200, 800, 500}) {
                Optional<String> texte = decoder(reduire(photo, cote));
                if (texte.isPresent()) {
                    return texte;
                }
            }
            return Optional.empty();
        } catch (IOException | RuntimeException e) {
            return Optional.empty();
        }
    }

    private static BufferedImage charger(byte[] octets) throws IOException {
        try (ImageInputStream flux = ImageIO.createImageInputStream(new ByteArrayInputStream(octets))) {
            Iterator<ImageReader> lecteurs = ImageIO.getImageReaders(flux);
            if (!lecteurs.hasNext()) {
                return null;
            }
            ImageReader lecteur = lecteurs.next();
            try {
                lecteur.setInput(flux);
                long largeur = lecteur.getWidth(0);
                long hauteur = lecteur.getHeight(0);
                if (largeur * hauteur > PIXELS_MAX) {
                    return null;
                }
                ImageReadParam reglage = lecteur.getDefaultReadParam();
                int pas = (int) Math.max(1, Math.max(largeur, hauteur) / COTE_LECTURE);
                reglage.setSourceSubsampling(pas, pas, 0, 0);
                return lecteur.read(0, reglage);
            } finally {
                lecteur.dispose();
            }
        }
    }

    private static BufferedImage reduire(BufferedImage source, int coteMax) {
        double echelle = Math.min(1.0, (double) coteMax / Math.max(source.getWidth(), source.getHeight()));
        int largeur = Math.max(1, (int) (source.getWidth() * echelle));
        int hauteur = Math.max(1, (int) (source.getHeight() * echelle));
        BufferedImage cible = new BufferedImage(largeur, hauteur, BufferedImage.TYPE_INT_RGB);
        Graphics2D dessin = cible.createGraphics();
        dessin.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        dessin.drawImage(source, 0, 0, largeur, hauteur, Color.WHITE, null);
        dessin.dispose();
        return cible;
    }

    private static Optional<String> decoder(BufferedImage image) {
        int largeur = image.getWidth();
        int hauteur = image.getHeight();
        int[] pixels = image.getRGB(0, 0, largeur, hauteur, null, 0, largeur);
        BinaryBitmap bitmap = new BinaryBitmap(new HybridBinarizer(new RGBLuminanceSource(largeur, hauteur, pixels)));
        try {
            return Optional.of(new QRCodeReader()
                    .decode(bitmap, Map.of(DecodeHintType.TRY_HARDER, Boolean.TRUE)).getText());
        } catch (ReaderException e) {
            return Optional.empty();
        }
    }
}
