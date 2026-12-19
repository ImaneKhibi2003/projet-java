package com.antigaspi.service.export;

import com.antigaspi.model.Reservation;
import com.antigaspi.model.Role;
import com.antigaspi.model.StatutReservation;
import com.antigaspi.model.Utilisateur;
import com.antigaspi.service.recherche.TexteUtil;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * Fabrique les fichiers CSV exportés. Format pensé pour s'ouvrir directement dans Excel (version française) :
 *  - UTF-8 avec BOM (les accents s'affichent correctement) ;
 *  - séparateur point-virgule, fin de ligne CRLF ;
 *  - nombres avec virgule décimale ("20,00") ;
 *  - protection contre l'injection de formules : une cellule de texte qui commence par = + - @ (ou tabulation,
 *    retour chariot) est précédée d'une apostrophe, pour qu'Excel ne l'exécute pas.
 */
public class ExportCsvService {

    public static final char SEPARATEUR = ';';
    private static final String FIN_DE_LIGNE = "\r\n";
    private static final String DEBUTS_DANGEREUX = "=+-@\t\r";
    private static final byte[] BOM_UTF8 = {(byte) 0xEF, (byte) 0xBB, (byte) 0xBF};
    private static final DateTimeFormatter DATE_HEURE = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
    private static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    /** Une ligne par réservation, dans l'ordre de la liste fournie. */
    public byte[] reservations(List<Reservation> reservations) {
        StringBuilder csv = new StringBuilder();
        ligne(csv, "Date de réservation", "Code de retrait", "Statut", "Panier", "Quantité",
                "Prix unitaire (DH)", "Total (DH)", "Client", "Email du client");
        for (Reservation r : reservations) {
            BigDecimal prix = r.getPanier().getPrixReduit();
            ligne(csv,
                    r.getDateReservation().format(DATE_HEURE),
                    r.getCodeRetrait(),
                    libelle(r.getStatut()),
                    r.getPanier().getTitre(),
                    String.valueOf(r.getQuantite()),
                    montant(prix),
                    montant(prix.multiply(BigDecimal.valueOf(r.getQuantite()))),
                    r.getUtilisateur().getPrenom() + " " + r.getUtilisateur().getNom(),
                    r.getUtilisateur().getEmail());
        }
        return versOctets(csv);
    }

    /** Une ligne par utilisateur. Le hash du mot de passe n'est JAMAIS exporté. */
    public byte[] utilisateurs(List<Utilisateur> utilisateurs) {
        StringBuilder csv = new StringBuilder();
        ligne(csv, "Nom", "Prénom", "Email", "Rôle", "Date d'inscription");
        for (Utilisateur u : utilisateurs) {
            ligne(csv, u.getNom(), u.getPrenom(), u.getEmail(), libelle(u.getRole()),
                    u.getDateInscription().format(DATE));
        }
        return versOctets(csv);
    }

    /**
     * Nom de fichier sans accent ni caractère spécial, par exemple
     * nomFichier("reservations", "Boulangerie Al Baraka", 29/11/2026) = "reservations-boulangerie-al-baraka-2026-11-29.csv".
     * Si nom est vide ou ne contient aucun caractère utilisable, il est omis.
     */
    public static String nomFichier(String prefixe, String nom, LocalDate jour) {
        String slug = TexteUtil.simplifier(nom).replaceAll("[^a-z0-9]+", "-").replaceAll("^-+|-+$", "");
        return prefixe + (slug.isEmpty() ? "" : "-" + slug) + "-" + jour + ".csv";
    }

    /** Met une valeur en forme de cellule CSV : protection des formules puis guillemets si nécessaire. */
    public static String cellule(String valeur) {
        String v = valeur == null ? "" : valeur;
        if (!v.isEmpty() && DEBUTS_DANGEREUX.indexOf(v.charAt(0)) >= 0) {
            v = "'" + v;
        }
        boolean aProteger = v.indexOf(SEPARATEUR) >= 0 || v.indexOf('"') >= 0
                || v.indexOf('\n') >= 0 || v.indexOf('\r') >= 0 || !v.equals(v.trim());
        return aProteger ? '"' + v.replace("\"", "\"\"") + '"' : v;
    }

    // ------------------------------------------------------------------ outils

    private static void ligne(StringBuilder csv, String... cellules) {
        for (int i = 0; i < cellules.length; i++) {
            if (i > 0) {
                csv.append(SEPARATEUR);
            }
            csv.append(cellule(cellules[i]));
        }
        csv.append(FIN_DE_LIGNE);
    }

    private static byte[] versOctets(StringBuilder csv) {
        byte[] texte = csv.toString().getBytes(StandardCharsets.UTF_8);
        byte[] resultat = new byte[BOM_UTF8.length + texte.length];
        System.arraycopy(BOM_UTF8, 0, resultat, 0, BOM_UTF8.length);
        System.arraycopy(texte, 0, resultat, BOM_UTF8.length, texte.length);
        return resultat;
    }

    /** Montant à 2 décimales avec virgule, indépendant de la langue du serveur. */
    private static String montant(BigDecimal valeur) {
        return valeur.setScale(2, RoundingMode.HALF_UP).toPlainString().replace('.', ',');
    }

    private static String libelle(StatutReservation statut) {
        return switch (statut) {
            case RESERVEE -> "Réservée";
            case RETIREE -> "Retirée";
            case ANNULEE -> "Annulée";
            case EXPIREE -> "Expirée";
        };
    }

    private static String libelle(Role role) {
        return switch (role) {
            case CLIENT -> "Client";
            case COMMERCANT -> "Commerçant";
            case ADMIN -> "Administrateur";
        };
    }
}
