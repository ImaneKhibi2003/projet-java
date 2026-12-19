package com.antigaspi.service.export;

import com.antigaspi.service.export.PdfSimple.Police;
import org.junit.jupiter.api.Test;

import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Locale;

import static org.junit.jupiter.api.Assertions.*;

/** Tests du générateur PDF : encodage du texte, mesures, découpage en lignes et structure du fichier. */
class PdfSimpleTest {

    // ------------------------------------------------------------------ encodage du texte

    @Test
    void echapperProtegeLesParenthesesEtLAntislash() {
        assertEquals("(a\\(b\\)\\\\c)", PdfSimple.echapper("a(b)\\c"));
    }

    @Test
    void echapperEncodeLesAccentsFrancaisEnWindows1252() {
        // é = octal 351, à = 340, ç = 347
        assertEquals("(R\\351serv\\351e \\340 \\347a)", PdfSimple.echapper("Réservée à ça"));
        assertEquals("(\\311conomie)", PdfSimple.echapper("Économie"));
    }

    @Test
    void echapperRemplaceLesCaracteresNonSupportesParUnPointDInterrogation() {
        assertEquals("(Zo\\353 ?)", PdfSimple.echapper("Zoë ★"));
        assertEquals("(a?b)", PdfSimple.echapper("a\uD83D\uDE00b"));   // emoji : un seul "?"
        assertEquals("(????)", PdfSimple.echapper("\u0633\u0644\u0627\u0645")); // lettres arabes
    }

    @Test
    void echapperRemplaceLesSautsDeLigneEtTabulationsParDesEspaces() {
        assertEquals("(a b c)", PdfSimple.echapper("a\nb\tc"));
    }

    @Test
    void echapperAccepteLeTexteNul() {
        assertEquals("()", PdfSimple.echapper(null));
    }

    // ------------------------------------------------------------------ mesures

    @Test
    void largeurDuCourierEstExacte() {
        assertEquals(36.0, PdfSimple.largeurTexte("AAAAAA", Police.COURIER_GRAS, 10), 0.0001);
    }

    @Test
    void largeurDependDeLaPoliceEtDesLettres() {
        assertTrue(PdfSimple.largeurTexte("mmmm", Police.HELVETICA, 12) > PdfSimple.largeurTexte("iiii", Police.HELVETICA, 12));
        assertTrue(PdfSimple.largeurTexte("Bonjour", Police.HELVETICA_GRAS, 12)
                > PdfSimple.largeurTexte("Bonjour", Police.HELVETICA, 12));
        // un caractère accentué a la largeur de sa lettre de base
        assertEquals(PdfSimple.largeurTexte("e", Police.HELVETICA, 12), PdfSimple.largeurTexte("é", Police.HELVETICA, 12), 0.0001);
        // la largeur est proportionnelle à la taille
        assertEquals(2 * PdfSimple.largeurTexte("Test", Police.HELVETICA, 10),
                PdfSimple.largeurTexte("Test", Police.HELVETICA, 20), 0.0001);
    }

    // ------------------------------------------------------------------ découpage en lignes

    @Test
    void couperRespecteLaLargeurMaximale() {
        String texte = "Croissants, pains au chocolat et baguettes du jour pour toute la famille";
        List<String> lignes = PdfSimple.couper(texte, Police.HELVETICA, 11, 150);

        assertTrue(lignes.size() > 1);
        for (String ligne : lignes) {
            assertTrue(PdfSimple.largeurTexte(ligne, Police.HELVETICA, 11) <= 150, "ligne trop large : " + ligne);
        }
        assertEquals(texte, String.join(" ", lignes)); // aucun mot perdu
    }

    @Test
    void couperGardeUneSeuleLigneSiLeTexteTient() {
        assertEquals(List.of("Boulangerie Al Baraka"), PdfSimple.couper("Boulangerie Al Baraka", Police.HELVETICA, 11, 400));
    }

    @Test
    void couperDecoupeUnMotPlusLongQueLaLigne() {
        String mot = "A".repeat(100);
        List<String> lignes = PdfSimple.couper(mot, Police.HELVETICA, 11, 100);

        assertTrue(lignes.size() > 1);
        for (String ligne : lignes) {
            assertTrue(PdfSimple.largeurTexte(ligne, Police.HELVETICA, 11) <= 100);
        }
        assertEquals(mot, String.join("", lignes));
    }

    @Test
    void couperRetourneToujoursAuMoinsUneLigne() {
        assertEquals(List.of(""), PdfSimple.couper(null, Police.HELVETICA, 11, 100));
        assertEquals(List.of(""), PdfSimple.couper("   ", Police.HELVETICA, 11, 100));
    }

    // ------------------------------------------------------------------ fichier PDF

    @Test
    void leFichierPdfEstBienForme() {
        byte[] octets = new PdfSimple()
                .titre("Test")
                .rectanglePlein(0, 0, 100, 50, 0x2E7D32)
                .rectangleContour(10, 10, 80, 30, 0xFF9800, 2)
                .ligne(0, 5, 100, 5, 0x000000, 1)
                .texte("Bonjour", 20, 20, Police.HELVETICA, 12, 0x000000)
                .versOctets();
        String pdf = new String(octets, StandardCharsets.ISO_8859_1);

        assertTrue(pdf.startsWith("%PDF-1.4\n"));
        assertTrue(pdf.endsWith("%%EOF\n"));
        assertTrue(pdf.contains("/MediaBox [0 0 595 842]"));
        assertTrue(pdf.contains("(Bonjour) Tj"));

        // startxref pointe bien sur la table des références
        int indexStartxref = pdf.lastIndexOf("startxref\n");
        int debutTable = Integer.parseInt(pdf.substring(indexStartxref + "startxref\n".length(), pdf.indexOf('\n', indexStartxref + 10)).trim());
        assertTrue(pdf.substring(debutTable).startsWith("xref\n0 9\n"));

        // chaque entrée de la table (20 caractères) pointe sur "<n> 0 obj"
        int premiereEntree = debutTable + "xref\n0 9\n".length() + 20; // on saute l'entrée 0
        for (int objet = 1; objet <= 8; objet++) {
            String entree = pdf.substring(premiereEntree + (objet - 1) * 20, premiereEntree + objet * 20);
            assertTrue(entree.matches("\\d{10} 00000 n \n"), "entrée mal formée : " + entree);
            int position = Integer.parseInt(entree.substring(0, 10));
            assertTrue(pdf.substring(position).startsWith(objet + " 0 obj\n"), "objet " + objet + " mal positionné");
        }
    }

    @Test
    void laLongueurDuFluxCorrespondAuContenu() {
        byte[] octets = new PdfSimple().texte("Abc", 10, 10, Police.HELVETICA, 12, 0x000000).versOctets();
        String pdf = new String(octets, StandardCharsets.ISO_8859_1);
        int indexLength = pdf.indexOf("/Length ") + "/Length ".length();
        int longueur = Integer.parseInt(pdf.substring(indexLength, pdf.indexOf(' ', indexLength)));
        int debutFlux = pdf.indexOf("stream\n") + "stream\n".length();
        int finFlux = pdf.indexOf("\nendstream");
        assertEquals(longueur, finFlux - debutFlux);
    }

    @Test
    void leTitreAccentueEstEcritEnUtf16() {
        String pdf = new String(new PdfSimple().titre("Reçu").versOctets(), StandardCharsets.ISO_8859_1);
        assertTrue(pdf.contains("/Title <FEFF0052006500E70075>"));
    }

    @Test
    void lesNombresNeDependentPasDeLaLangueDuServeur() {
        Locale ancienne = Locale.getDefault();
        try {
            Locale.setDefault(Locale.FRANCE); // virgule décimale : ne doit rien changer
            String pdf = new String(new PdfSimple()
                    .texte("x", 10.5, 20.25, Police.HELVETICA, 12, 0x2E7D32).versOctets(), StandardCharsets.ISO_8859_1);
            assertTrue(pdf.contains("BT /F1 12.00 Tf 0.18 0.49 0.20 rg 10.50 20.25 Td (x) Tj ET"), pdf);
        } finally {
            Locale.setDefault(ancienne);
        }
    }
}
