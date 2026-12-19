package com.antigaspi.service.export;

import java.io.ByteArrayOutputStream;
import java.nio.charset.Charset;
import java.nio.charset.CharsetEncoder;
import java.nio.charset.StandardCharsets;
import java.text.Normalizer;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Générateur PDF minimal : une page A4, du texte, des rectangles et des lignes. Aucune bibliothèque externe.
 *
 * - Polices standard du PDF (Helvetica, Helvetica gras, Courier gras) : rien à embarquer.
 * - Accents français gérés (encodage Windows-1252). Un caractère hors de cet encodage (lettres arabes, emoji...)
 *   est remplacé par "?".
 * - Les coordonnées sont en points (1/72 de pouce), origine en BAS à gauche de la page.
 * - Le contenu de la page n'est pas compressé : le fichier reste petit et lisible pour les tests.
 */
public final class PdfSimple {

    public static final int LARGEUR_PAGE = 595;
    public static final int HAUTEUR_PAGE = 842;

    public enum Police {
        HELVETICA("F1", "Helvetica"),
        HELVETICA_GRAS("F2", "Helvetica-Bold"),
        COURIER_GRAS("F3", "Courier-Bold");

        private final String nomRessource;
        private final String nomPolice;

        Police(String nomRessource, String nomPolice) {
            this.nomRessource = nomRessource;
            this.nomPolice = nomPolice;
        }
    }

    // Largeurs des caractères ASCII 32 à 126, en millièmes de la taille de police (métriques Adobe Helvetica).
    private static final int[] LARGEURS_HELVETICA = {
            278, 278, 355, 556, 556, 889, 667, 191, 333, 333, 389, 584, 278, 333, 278, 278,
            556, 556, 556, 556, 556, 556, 556, 556, 556, 556, 278, 278, 584, 584, 584, 556,
            1015, 667, 667, 722, 722, 667, 611, 778, 722, 278, 500, 667, 556, 833, 722, 778,
            667, 778, 722, 667, 611, 722, 667, 944, 667, 667, 611, 278, 278, 278, 469, 556,
            333, 556, 556, 500, 556, 556, 278, 556, 556, 222, 222, 500, 222, 833, 556, 556,
            556, 556, 333, 500, 278, 556, 500, 722, 500, 500, 500, 334, 260, 334, 584};

    private static final int[] LARGEURS_HELVETICA_GRAS = {
            278, 333, 474, 556, 556, 889, 722, 238, 333, 333, 389, 584, 278, 333, 278, 278,
            556, 556, 556, 556, 556, 556, 556, 556, 556, 556, 333, 333, 584, 584, 584, 611,
            975, 722, 722, 722, 722, 667, 611, 778, 722, 278, 556, 722, 611, 833, 722, 778,
            667, 778, 722, 667, 611, 722, 667, 944, 667, 667, 611, 333, 278, 333, 584, 556,
            333, 556, 611, 556, 611, 556, 333, 611, 611, 278, 278, 556, 278, 889, 611, 611,
            611, 611, 389, 556, 333, 611, 556, 778, 556, 556, 500, 389, 280, 389, 584};

    private static final Charset WINDOWS_1252 = Charset.forName("windows-1252");

    private final StringBuilder contenu = new StringBuilder();
    private String titre = "";

    /** Titre du document (propriétés du fichier PDF). */
    public PdfSimple titre(String titre) {
        this.titre = titre == null ? "" : titre;
        return this;
    }

    // ------------------------------------------------------------------ dessin

    public PdfSimple rectanglePlein(double x, double y, double largeur, double hauteur, int rgb) {
        contenu.append("q ").append(couleur(rgb)).append(" rg ")
                .append(nb(x)).append(' ').append(nb(y)).append(' ')
                .append(nb(largeur)).append(' ').append(nb(hauteur)).append(" re f Q\n");
        return this;
    }

    public PdfSimple rectangleContour(double x, double y, double largeur, double hauteur, int rgb, double epaisseur) {
        contenu.append("q ").append(nb(epaisseur)).append(" w ").append(couleur(rgb)).append(" RG ")
                .append(nb(x)).append(' ').append(nb(y)).append(' ')
                .append(nb(largeur)).append(' ').append(nb(hauteur)).append(" re S Q\n");
        return this;
    }

    public PdfSimple ligne(double x1, double y1, double x2, double y2, int rgb, double epaisseur) {
        contenu.append("q ").append(nb(epaisseur)).append(" w ").append(couleur(rgb)).append(" RG ")
                .append(nb(x1)).append(' ').append(nb(y1)).append(" m ")
                .append(nb(x2)).append(' ').append(nb(y2)).append(" l S Q\n");
        return this;
    }

    /** Écrit une ligne de texte dont le coin bas gauche de la ligne de base est en (x, y). */
    public PdfSimple texte(String texte, double x, double y, Police police, double taille, int rgb) {
        contenu.append("BT /").append(police.nomRessource).append(' ').append(nb(taille)).append(" Tf ")
                .append(couleur(rgb)).append(" rg ")
                .append(nb(x)).append(' ').append(nb(y)).append(" Td ")
                .append(echapper(texte)).append(" Tj ET\n");
        return this;
    }

    // ------------------------------------------------------------------ mesures de texte

    /** Largeur approximative d'un texte, en points (exacte pour Courier, très proche pour Helvetica). */
    public static double largeurTexte(String texte, Police police, double taille) {
        double total = 0;
        for (char c : texte.toCharArray()) {
            total += largeurCaractere(c, police);
        }
        return total * taille / 1000.0;
    }

    /**
     * Coupe un texte en lignes qui tiennent dans largeurMax. Un mot plus long qu'une ligne est coupé.
     * Retourne toujours au moins une ligne (éventuellement vide).
     */
    public static List<String> couper(String texte, Police police, double taille, double largeurMax) {
        List<String> lignes = new ArrayList<>();
        StringBuilder courante = new StringBuilder();
        String nettoye = texte == null ? "" : texte.trim();
        if (!nettoye.isEmpty()) {
            for (String mot : nettoye.split("\\s+")) {
                // mot trop long pour une ligne : on le découpe en morceaux
                while (largeurTexte(mot, police, taille) > largeurMax) {
                    int fin = 1;
                    while (fin < mot.length() && largeurTexte(mot.substring(0, fin + 1), police, taille) <= largeurMax) {
                        fin++;
                    }
                    if (courante.length() > 0) {
                        lignes.add(courante.toString());
                        courante.setLength(0);
                    }
                    lignes.add(mot.substring(0, fin));
                    mot = mot.substring(fin);
                }
                String candidate = courante.length() == 0 ? mot : courante + " " + mot;
                if (largeurTexte(candidate, police, taille) <= largeurMax) {
                    courante.setLength(0);
                    courante.append(candidate);
                } else {
                    lignes.add(courante.toString());
                    courante.setLength(0);
                    courante.append(mot);
                }
            }
        }
        lignes.add(courante.toString());
        return lignes;
    }

    // ------------------------------------------------------------------ fichier PDF

    /** Assemble le fichier PDF complet (en-tête, objets, table des références, fin de fichier). */
    public byte[] versOctets() {
        ByteArrayOutputStream sortie = new ByteArrayOutputStream();
        List<Integer> positions = new ArrayList<>();

        ecrire(sortie, "%PDF-1.4\n");
        sortie.writeBytes(new byte[]{'%', (byte) 0xE2, (byte) 0xE3, (byte) 0xCF, (byte) 0xD3, '\n'}); // fichier binaire

        objet(sortie, positions, "<< /Type /Catalog /Pages 2 0 R >>");
        objet(sortie, positions, "<< /Type /Pages /Kids [3 0 R] /Count 1 >>");
        objet(sortie, positions, "<< /Type /Page /Parent 2 0 R /MediaBox [0 0 " + LARGEUR_PAGE + " " + HAUTEUR_PAGE
                + "] /Resources << /Font << /F1 5 0 R /F2 6 0 R /F3 7 0 R >> >> /Contents 4 0 R >>");

        byte[] page = contenu.toString().getBytes(StandardCharsets.US_ASCII);
        objet(sortie, positions, "<< /Length " + page.length + " >>\nstream\n"
                + new String(page, StandardCharsets.US_ASCII) + "\nendstream");

        for (Police police : Police.values()) {
            objet(sortie, positions, "<< /Type /Font /Subtype /Type1 /BaseFont /" + police.nomPolice
                    + " /Encoding /WinAnsiEncoding >>");
        }
        objet(sortie, positions, "<< /Title " + chaineUtf16(titre)
                + " /Creator (Anti-gaspillage alimentaire) /Producer (Anti-gaspillage alimentaire) >>");

        int debutTable = sortie.size();
        ecrire(sortie, "xref\n0 " + (positions.size() + 1) + "\n");
        ecrire(sortie, "0000000000 65535 f \n");
        for (int position : positions) {
            ecrire(sortie, String.format(Locale.ROOT, "%010d 00000 n \n", position));
        }
        ecrire(sortie, "trailer\n<< /Size " + (positions.size() + 1) + " /Root 1 0 R /Info 8 0 R >>\n");
        ecrire(sortie, "startxref\n" + debutTable + "\n%%EOF\n");
        return sortie.toByteArray();
    }

    // ------------------------------------------------------------------ outils

    /** Texte en chaîne littérale PDF : encodage Windows-1252, parenthèses et antislash protégés. */
    static String echapper(String texte) {
        CharsetEncoder encodeur = WINDOWS_1252.newEncoder();
        StringBuilder sb = new StringBuilder("(");
        String source = texte == null ? "" : texte;
        source.codePoints().forEach(codePoint -> {
            String caractere = new String(Character.toChars(codePoint));
            int valeur;
            if (Character.isISOControl(codePoint)) {
                valeur = ' '; // retour à la ligne, tabulation... : un simple espace
            } else if (encodeur.canEncode(caractere)) {
                valeur = caractere.getBytes(WINDOWS_1252)[0] & 0xFF;
            } else {
                valeur = '?';
            }
            if (valeur == '(' || valeur == ')' || valeur == '\\') {
                sb.append('\\').append((char) valeur);
            } else if (valeur < 32 || valeur > 126) {
                sb.append(String.format(Locale.ROOT, "\\%03o", valeur));
            } else {
                sb.append((char) valeur);
            }
        });
        return sb.append(')').toString();
    }

    private static int largeurCaractere(char c, Police police) {
        if (police == Police.COURIER_GRAS) {
            return 600;
        }
        int[] table = police == Police.HELVETICA_GRAS ? LARGEURS_HELVETICA_GRAS : LARGEURS_HELVETICA;
        char base = c;
        if (c > 126) { // é, à, ç... ont la largeur de leur lettre de base
            base = Normalizer.normalize(String.valueOf(c), Normalizer.Form.NFD).charAt(0);
        }
        return base >= 32 && base <= 126 ? table[base - 32] : 556;
    }

    private static void objet(ByteArrayOutputStream sortie, List<Integer> positions, String corps) {
        positions.add(sortie.size());
        ecrire(sortie, positions.size() + " 0 obj\n" + corps + "\nendobj\n");
    }

    private static void ecrire(ByteArrayOutputStream sortie, String texte) {
        sortie.writeBytes(texte.getBytes(StandardCharsets.ISO_8859_1));
    }

    /** Chaîne PDF en UTF-16 (accents autorisés), écrite en hexadécimal. */
    private static String chaineUtf16(String texte) {
        StringBuilder sb = new StringBuilder("<FEFF");
        for (byte b : texte.getBytes(StandardCharsets.UTF_16BE)) {
            sb.append(String.format(Locale.ROOT, "%02X", b & 0xFF));
        }
        return sb.append('>').toString();
    }

    private static String couleur(int rgb) {
        return nb(((rgb >> 16) & 0xFF) / 255.0) + " " + nb(((rgb >> 8) & 0xFF) / 255.0) + " " + nb((rgb & 0xFF) / 255.0);
    }

    private static String nb(double valeur) {
        return String.format(Locale.ROOT, "%.2f", valeur);
    }
}
