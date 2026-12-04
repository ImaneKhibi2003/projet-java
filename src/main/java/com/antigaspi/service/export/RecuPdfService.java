package com.antigaspi.service.export;

import com.antigaspi.exception.BusinessException;
import com.antigaspi.model.Commerce;
import com.antigaspi.model.Panier;
import com.antigaspi.model.Reservation;
import com.antigaspi.model.StatutReservation;
import com.antigaspi.model.Utilisateur;
import com.antigaspi.service.export.PdfSimple.Police;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * Produit le reçu PDF d'une réservation : code de retrait, commerce, panier, montants, période de retrait.
 * Un reçu existe pour une réservation en cours (RESERVEE) ou déjà retirée (RETIREE), jamais pour une
 * réservation annulée ou expirée (son code n'est plus valable).
 */
public class RecuPdfService {

    private static final int VERT = 0x2E7D32;
    private static final int ORANGE = 0xFF9800;
    private static final int BLANC = 0xFFFFFF;
    private static final int NOIR = 0x212121;
    private static final int GRIS = 0x666666;

    private static final double MARGE = 50;
    private static final double LARGEUR_UTILE = PdfSimple.LARGEUR_PAGE - 2 * MARGE;
    private static final double DECALAGE_VALEUR = 140;
    private static final double INTERLIGNE = 14;
    private static final int LONGUEUR_MAX_DESCRIPTION = 180;

    private static final DateTimeFormatter DATE_HEURE = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    /** Vrai pour les statuts qui donnent droit à un reçu. */
    public static boolean recuDisponible(StatutReservation statut) {
        return statut == StatutReservation.RESERVEE || statut == StatutReservation.RETIREE;
    }

    /** Nom de fichier du reçu, par exemple "recu-A1B2C3.pdf". */
    public static String nomFichier(Reservation reservation) {
        return "recu-" + reservation.getCodeRetrait().replaceAll("[^A-Za-z0-9]", "") + ".pdf";
    }

    public byte[] genererRecu(Reservation reservation) {
        return genererRecu(reservation, LocalDateTime.now());
    }

    /** maintenant : date affichée en pied de page (paramètre pour pouvoir tester). */
    public byte[] genererRecu(Reservation reservation, LocalDateTime maintenant) {
        if (!recuDisponible(reservation.getStatut())) {
            throw new BusinessException("Aucun reçu n'est disponible pour une réservation annulée ou expirée");
        }
        Panier panier = reservation.getPanier();
        Commerce commerce = panier.getCommerce();
        Utilisateur client = reservation.getUtilisateur();
        String titreDocument = reservation.getStatut() == StatutReservation.RETIREE
                ? "Reçu de retrait" : "Reçu de réservation";

        PdfSimple pdf = new PdfSimple().titre(titreDocument + " " + reservation.getCodeRetrait());

        // bandeau d'en-tête
        pdf.rectanglePlein(0, PdfSimple.HAUTEUR_PAGE - 95, PdfSimple.LARGEUR_PAGE, 95, VERT);
        pdf.texte("Anti-gaspillage alimentaire", MARGE, PdfSimple.HAUTEUR_PAGE - 45, Police.HELVETICA_GRAS, 22, BLANC);
        pdf.texte(titreDocument, MARGE, PdfSimple.HAUTEUR_PAGE - 72, Police.HELVETICA, 14, BLANC);

        // encadré du code de retrait
        double y = PdfSimple.HAUTEUR_PAGE - 95 - 40;
        pdf.rectangleContour(MARGE, y - 100, LARGEUR_UTILE, 100, ORANGE, 2);
        pdf.texte("CODE DE RETRAIT", MARGE + 14, y - 22, Police.HELVETICA_GRAS, 10, GRIS);
        String code = reservation.getCodeRetrait();
        double largeurCode = PdfSimple.largeurTexte(code, Police.COURIER_GRAS, 44);
        pdf.texte(code, (PdfSimple.LARGEUR_PAGE - largeurCode) / 2, y - 70, Police.COURIER_GRAS, 44, NOIR);
        String consigne = "À présenter au commerçant lors du retrait";
        pdf.texte(consigne, (PdfSimple.LARGEUR_PAGE - PdfSimple.largeurTexte(consigne, Police.HELVETICA, 10)) / 2,
                y - 90, Police.HELVETICA, 10, GRIS);
        y -= 100 + 30;

        // commerce
        y = section(pdf, "Commerce", y);
        y = ligne(pdf, "Nom", commerce.getNom(), y);
        y = ligne(pdf, "Adresse", commerce.getAdresse() + ", " + commerce.getVille(), y);
        if (commerce.getTelephone() != null && !commerce.getTelephone().isBlank()) {
            y = ligne(pdf, "Téléphone", commerce.getTelephone(), y);
        }

        // panier
        y = section(pdf, "Panier", y - 12);
        BigDecimal total = panier.getPrixReduit().multiply(BigDecimal.valueOf(reservation.getQuantite()));
        BigDecimal economie = panier.getPrixInitial().subtract(panier.getPrixReduit())
                .multiply(BigDecimal.valueOf(reservation.getQuantite()));
        y = ligne(pdf, "Panier", panier.getTitre(), y);
        y = ligne(pdf, "Catégorie", panier.getCategorie(), y);
        if (panier.getDescription() != null && !panier.getDescription().isBlank()) {
            y = ligne(pdf, "Description", tronquer(panier.getDescription()), y);
        }
        y = ligne(pdf, "Quantité", String.valueOf(reservation.getQuantite()), y);
        y = ligne(pdf, "Prix unitaire",
                montant(panier.getPrixReduit()) + " (au lieu de " + montant(panier.getPrixInitial()) + ")", y);
        y = ligne(pdf, "Total", montant(total), y);
        y = ligne(pdf, "Économie", montant(economie), y);

        // retrait
        y = section(pdf, "Retrait", y - 12);
        y = ligne(pdf, "Période", "du " + panier.getDateDebutRetrait().format(DATE_HEURE)
                + " au " + panier.getDateFinRetrait().format(DATE_HEURE), y);
        y = ligne(pdf, "Statut", reservation.getStatut() == StatutReservation.RETIREE ? "Retirée" : "Réservée", y);

        // client
        y = section(pdf, "Client", y - 12);
        y = ligne(pdf, "Nom", client.getPrenom() + " " + client.getNom(), y);
        ligne(pdf, "Email", client.getEmail(), y);

        // pied de page
        pdf.ligne(MARGE, 75, MARGE + LARGEUR_UTILE, 75, VERT, 1);
        pdf.texte("Réservation effectuée le " + reservation.getDateReservation().format(DATE_HEURE)
                + " - Reçu généré le " + maintenant.format(DATE_HEURE), MARGE, 58, Police.HELVETICA, 9, GRIS);
        pdf.texte("Ce reçu atteste de la réservation. Il ne tient pas lieu de facture.", MARGE, 44,
                Police.HELVETICA, 9, GRIS);

        return pdf.versOctets();
    }

    // ------------------------------------------------------------------ mise en page

    /** Titre de section souligné ; retourne l'ordonnée où commencent les lignes. */
    private static double section(PdfSimple pdf, String titre, double y) {
        pdf.texte(titre, MARGE, y, Police.HELVETICA_GRAS, 12, VERT);
        pdf.ligne(MARGE, y - 6, MARGE + LARGEUR_UTILE, y - 6, VERT, 0.8);
        return y - 24;
    }

    /** Une ligne « libellé : valeur » (la valeur passe à la ligne si elle est longue) ; retourne la nouvelle ordonnée. */
    private static double ligne(PdfSimple pdf, String libelle, String valeur, double y) {
        pdf.texte(libelle, MARGE, y, Police.HELVETICA_GRAS, 10, GRIS);
        List<String> lignes = PdfSimple.couper(valeur, Police.HELVETICA, 11, LARGEUR_UTILE - DECALAGE_VALEUR);
        double courant = y;
        for (String texte : lignes) {
            pdf.texte(texte, MARGE + DECALAGE_VALEUR, courant, Police.HELVETICA, 11, NOIR);
            courant -= INTERLIGNE;
        }
        return courant - 4;
    }

    private static String tronquer(String texte) {
        String propre = texte.trim();
        return propre.length() <= LONGUEUR_MAX_DESCRIPTION
                ? propre : propre.substring(0, LONGUEUR_MAX_DESCRIPTION - 3) + "...";
    }

    /** Montant à 2 décimales avec virgule, indépendant de la langue du serveur. */
    private static String montant(BigDecimal valeur) {
        return valeur.setScale(2, RoundingMode.HALF_UP).toPlainString().replace('.', ',') + " DH";
    }
}
