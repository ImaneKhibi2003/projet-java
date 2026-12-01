package com.antigaspi.service;

import com.antigaspi.dao.JpaUtil;
import com.antigaspi.model.Role;
import com.antigaspi.model.StatutReservation;
import com.antigaspi.model.Utilisateur;
import com.antigaspi.service.export.ExportCsvService;
import com.antigaspi.service.impl.ReservationServiceImpl;
import com.antigaspi.service.impl.UtilisateurServiceImpl;
import com.antigaspi.service.recherche.FiltreReservations;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Données de démo : commerce 1 = R1 (24/11 09:30, A1B2C3, Réservée, viennoiseries 20 DH) et
 * R2 (23/11 10:00, D4E5F6, Retirée, pâtisseries 30 DH), toutes deux à Sara Alaoui ;
 * commerce 2 = R3 (23/11 13:15, G7H8J9, Retirée, plat du jour 35 DH x 2, Karim Mansouri) et R4 (annulée).
 */
class ExportCsvServiceTest {

    private final ExportCsvService export = new ExportCsvService();
    private ReservationService reservations;
    private UtilisateurService utilisateurs;

    @BeforeEach
    void preparer() {
        JpaUtil.reinitialiserBase();
        reservations = new ReservationServiceImpl();
        utilisateurs = new UtilisateurServiceImpl();
    }

    private static String[] lignes(byte[] csv) {
        String texte = new String(csv, StandardCharsets.UTF_8);
        assertTrue(texte.startsWith("\uFEFF"), "le BOM UTF-8 doit être présent");
        return texte.substring(1).split("\r\n");
    }

    // -------------------------------------------------------------- cellule

    @Test
    void celluleProtegeLesFormulesLesSeparateursEtLesGuillemets() {
        assertEquals("Sara", ExportCsvService.cellule("Sara"));
        assertEquals("", ExportCsvService.cellule(null));
        assertEquals("", ExportCsvService.cellule(""));

        // injection de formules : une apostrophe empêche Excel d'exécuter la cellule
        assertEquals("'=1+1", ExportCsvService.cellule("=1+1"));
        assertEquals("'+33612345678", ExportCsvService.cellule("+33612345678"));
        assertEquals("'-5", ExportCsvService.cellule("-5"));
        assertEquals("'@SUM(A1)", ExportCsvService.cellule("@SUM(A1)"));
        assertEquals("a=b", ExportCsvService.cellule("a=b")); // seul le premier caractère compte

        // guillemets
        assertEquals("\"a;b\"", ExportCsvService.cellule("a;b"));
        assertEquals("\"dit \"\"bonjour\"\"\"", ExportCsvService.cellule("dit \"bonjour\""));
        assertEquals("\"ligne1\nligne2\"", ExportCsvService.cellule("ligne1\nligne2"));
        assertEquals("\" espace\"", ExportCsvService.cellule(" espace"));

        // les deux protections se combinent
        assertEquals("\"'=A;B\"", ExportCsvService.cellule("=A;B"));
    }

    // --------------------------------------------------------- réservations

    @Test
    void reservationsAUnBomUneEnteteEtDesFinsDeLigneCrlf() {
        byte[] csv = export.reservations(List.of());

        assertEquals((byte) 0xEF, csv[0]);
        assertEquals((byte) 0xBB, csv[1]);
        assertEquals((byte) 0xBF, csv[2]);
        String texte = new String(csv, StandardCharsets.UTF_8).substring(1);
        assertEquals("Date de réservation;Code de retrait;Statut;Panier;Quantité;Prix unitaire (DH);"
                + "Total (DH);Client;Email du client\r\n", texte);
    }

    @Test
    void reservationsDeLaBoulangerie() {
        String[] lignes = lignes(export.reservations(reservations.listerParCommerce(1L)));

        assertEquals(3, lignes.length); // en-tête + 2 réservations, plus récente d'abord
        assertEquals("24/11/2026 09:30;A1B2C3;Réservée;Panier viennoiseries;1;20,00;20,00;Sara Alaoui;sara@antigaspi.ma",
                lignes[1]);
        assertEquals("23/11/2026 10:00;D4E5F6;Retirée;Panier pâtisseries;1;30,00;30,00;Sara Alaoui;sara@antigaspi.ma",
                lignes[2]);
    }

    @Test
    void reservationsDuRestaurantCalculentLeTotal() {
        String[] lignes = lignes(export.reservations(reservations.listerParCommerce(2L)));

        assertEquals(3, lignes.length);
        assertTrue(lignes[1].contains("G7H8J9;Retirée;Panier plat du jour;2;35,00;70,00;Karim Mansouri"), lignes[1]);
        assertTrue(lignes[2].contains("K2L3M4;Annulée;"), lignes[2]);
    }

    @Test
    void reservationsExporteSeulementLaListeFiltree() {
        FiltreReservations filtre = new FiltreReservations(StatutReservation.RETIREE, null, null, null);
        String[] lignes = lignes(export.reservations(filtre.appliquer(reservations.listerParCommerce(1L))));

        assertEquals(2, lignes.length);
        assertTrue(lignes[1].contains("D4E5F6"));
        assertFalse(new String(export.reservations(filtre.appliquer(reservations.listerParCommerce(1L))),
                StandardCharsets.UTF_8).contains("A1B2C3"));
    }

    // ---------------------------------------------------------- utilisateurs

    @Test
    void utilisateursExporteTousLesComptesSansLeMotDePasse() {
        byte[] csv = export.utilisateurs(utilisateurs.listerTous());
        String[] lignes = lignes(csv);

        assertEquals("Nom;Prénom;Email;Rôle;Date d'inscription", lignes[0]);
        assertEquals(7, lignes.length); // en-tête + 6 utilisateurs
        assertTrue(lignes[1].matches("Admin;Super;admin@antigaspi\\.ma;Administrateur;\\d{2}/\\d{2}/\\d{4}"), lignes[1]);

        String texte = new String(csv, StandardCharsets.UTF_8);
        assertFalse(texte.contains("$2a$"), "le hash du mot de passe ne doit jamais être exporté");
        assertTrue(texte.contains(";Commerçant;"));
        assertTrue(texte.contains(";Client;"));
    }

    @Test
    void utilisateursProtegeLesNomsMalveillants() {
        Utilisateur piege = new Utilisateur();
        piege.setNom("=HYPERLINK(\"http://exemple.test\")");
        piege.setPrenom("+Eve");
        piege.setEmail("eve@test.ma");
        piege.setRole(Role.CLIENT);
        piege.setDateInscription(LocalDateTime.of(2026, 11, 1, 8, 0));

        String[] lignes = lignes(export.utilisateurs(List.of(piege)));

        assertEquals(2, lignes.length);
        assertTrue(lignes[1].startsWith("\"'=HYPERLINK(\"\"http://exemple.test\"\")\";'+Eve;eve@test.ma;Client;01/11/2026"),
                lignes[1]);
    }

    // ------------------------------------------------------------ nom de fichier

    @Test
    void nomFichierSansAccentNiCaractereSpecial() {
        LocalDate jour = LocalDate.of(2026, 11, 29);
        assertEquals("reservations-boulangerie-al-baraka-2026-11-29.csv",
                ExportCsvService.nomFichier("reservations", "Boulangerie Al Baraka", jour));
        assertEquals("reservations-cafe-creme-co-2026-11-29.csv",
                ExportCsvService.nomFichier("reservations", "Café Crème & Co !", jour));
        assertEquals("utilisateurs-2026-11-29.csv", ExportCsvService.nomFichier("utilisateurs", null, jour));
        assertEquals("reservations-2026-11-29.csv", ExportCsvService.nomFichier("reservations", "?!?", jour));
        assertFalse(ExportCsvService.nomFichier("reservations", "a\"b;c\\d", jour).contains("\""));
    }
}
