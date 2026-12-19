package com.antigaspi.service.export;

import com.antigaspi.exception.BusinessException;
import com.antigaspi.model.Commerce;
import com.antigaspi.model.Panier;
import com.antigaspi.model.Reservation;
import com.antigaspi.model.StatutReservation;
import com.antigaspi.model.Utilisateur;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Le texte du PDF n'est pas compressé : on peut y chercher les chaînes (les accents apparaissent en octal :
 * é = \351, è = \350, ç = \347, à = \340, É = \311).
 */
class RecuPdfServiceTest {

    private static final LocalDateTime MAINTENANT = LocalDateTime.of(2026, 11, 29, 14, 5);

    private final RecuPdfService service = new RecuPdfService();

    private static Reservation reservation(StatutReservation statut) {
        Utilisateur proprietaire = new Utilisateur();
        proprietaire.setId(2L);
        Commerce commerce = new Commerce();
        commerce.setId(1L);
        commerce.setNom("Boulangerie Al Baraka");
        commerce.setAdresse("12 rue Hassan II");
        commerce.setVille("Casablanca");
        commerce.setTelephone("0522000001");
        commerce.setCategorie("Boulangerie");
        commerce.setProprietaire(proprietaire);

        Panier panier = new Panier();
        panier.setId(1L);
        panier.setCommerce(commerce);
        panier.setTitre("Panier viennoiseries");
        panier.setCategorie("Boulangerie");
        panier.setDescription("Croissants et baguettes du jour");
        panier.setPrixInitial(new BigDecimal("60.00"));
        panier.setPrixReduit(new BigDecimal("20.00"));
        panier.setQuantiteTotale(5);
        panier.setQuantiteRestante(3);
        panier.setDateDebutRetrait(LocalDateTime.of(2026, 11, 20, 8, 0));
        panier.setDateFinRetrait(LocalDateTime.of(2026, 12, 31, 20, 0));

        Utilisateur client = new Utilisateur();
        client.setId(5L);
        client.setNom("Alaoui");
        client.setPrenom("Sara");
        client.setEmail("sara@antigaspi.ma");

        Reservation r = new Reservation();
        r.setId(1L);
        r.setPanier(panier);
        r.setUtilisateur(client);
        r.setQuantite(2);
        r.setCodeRetrait("A1B2C3");
        r.setStatut(statut);
        r.setDateReservation(LocalDateTime.of(2026, 11, 24, 9, 30));
        return r;
    }

    private String recu(Reservation r) {
        return new String(service.genererRecu(r, MAINTENANT), StandardCharsets.ISO_8859_1);
    }

    @Test
    void recuDUneReservationEnCours() {
        String pdf = recu(reservation(StatutReservation.RESERVEE));

        assertTrue(pdf.startsWith("%PDF-1.4"));
        assertTrue(pdf.endsWith("%%EOF\n"));
        assertTrue(pdf.contains("(A1B2C3)"), "le code de retrait doit figurer sur le reçu");
        assertTrue(pdf.contains("(Re\\347u de r\\351servation)"));
        assertTrue(pdf.contains("(R\\351serv\\351e)"));                      // statut
        assertTrue(pdf.contains("(Boulangerie Al Baraka)"));
        assertTrue(pdf.contains("(12 rue Hassan II, Casablanca)"));
        assertTrue(pdf.contains("(0522000001)"));
        assertTrue(pdf.contains("(Panier viennoiseries)"));
        assertTrue(pdf.contains("(Sara Alaoui)"));
        assertTrue(pdf.contains("(sara@antigaspi.ma)"));
    }

    @Test
    void recuCalculeLesMontants() {
        String pdf = recu(reservation(StatutReservation.RESERVEE));

        assertTrue(pdf.contains("(20,00 DH \\(au lieu de 60,00 DH\\))"), "prix unitaire");
        assertTrue(pdf.contains("(40,00 DH)"), "total : 2 x 20 DH");
        assertTrue(pdf.contains("(80,00 DH)"), "économie : (60 - 20) x 2");
    }

    @Test
    void recuAfficheLesDatesAuFormatFrancais() {
        String pdf = recu(reservation(StatutReservation.RESERVEE));

        assertTrue(pdf.contains("(du 20/11/2026 08:00 au 31/12/2026 20:00)"));
        assertTrue(pdf.contains("le 24/11/2026 09:30 - Re\\347u g\\351n\\351r\\351 le 29/11/2026 14:05"));
    }

    @Test
    void recuDUneReservationRetiree() {
        String pdf = recu(reservation(StatutReservation.RETIREE));

        assertTrue(pdf.contains("(Re\\347u de retrait)"));
        assertTrue(pdf.contains("(Retir\\351e)"));
        assertTrue(pdf.contains("(A1B2C3)"));
    }

    @Test
    void aucunRecuPourUneReservationAnnuleeOuExpiree() {
        String message = "Aucun reçu n'est disponible pour une réservation annulée ou expirée";
        assertEquals(message, assertThrows(BusinessException.class,
                () -> service.genererRecu(reservation(StatutReservation.ANNULEE), MAINTENANT)).getMessage());
        assertEquals(message, assertThrows(BusinessException.class,
                () -> service.genererRecu(reservation(StatutReservation.EXPIREE), MAINTENANT)).getMessage());
    }

    @Test
    void lesInformationsFacultativesNeSontAfficheesQueSiRenseignees() {
        Reservation sansOptions = reservation(StatutReservation.RESERVEE);
        sansOptions.getPanier().getCommerce().setTelephone(null);
        sansOptions.getPanier().setDescription("  ");
        String pdf = recu(sansOptions);

        assertFalse(pdf.contains("(T\\351l\\351phone)"));
        assertFalse(pdf.contains("(Description)"));

        String complet = recu(reservation(StatutReservation.RESERVEE));
        assertTrue(complet.contains("(T\\351l\\351phone)"));
        assertTrue(complet.contains("(Description)"));
    }

    @Test
    void uneDescriptionTresLongueEstTronquee() {
        Reservation r = reservation(StatutReservation.RESERVEE);
        r.getPanier().setDescription("mot ".repeat(100)); // 400 caractères
        String pdf = recu(r);

        assertTrue(pdf.contains("...)"), "la description tronquée se termine par des points de suspension");
        int occurrences = pdf.split("mot", -1).length - 1;
        assertTrue(occurrences >= 40 && occurrences <= 46, "occurrences de 'mot' : " + occurrences);
    }

    @Test
    void lesNomsAvecAccentsOuCaracteresNonLatinsNeCassentPasLeDocument() {
        Reservation r = reservation(StatutReservation.RESERVEE);
        r.getUtilisateur().setPrenom("Zoë");
        r.getUtilisateur().setNom("Ben (Zouïna) \u0633\u0644\u0627\u0645");
        r.getPanier().setTitre("Panier \\ spécial");
        String pdf = recu(r);

        assertTrue(pdf.contains("(Zo\\353 Ben \\(Zou\\357na\\) ????)"),
                "parenthèses protégées, ï encodé, lettres arabes remplacées");
        assertTrue(pdf.contains("(Panier \\\\ sp\\351cial)"));
        assertTrue(pdf.endsWith("%%EOF\n"));
    }

    @Test
    void nomDeFichierEtStatutsAvecRecu() {
        assertEquals("recu-A1B2C3.pdf", RecuPdfService.nomFichier(reservation(StatutReservation.RESERVEE)));

        Reservation bizarre = reservation(StatutReservation.RESERVEE);
        bizarre.setCodeRetrait("A1-B2 C3\"");
        assertEquals("recu-A1B2C3.pdf", RecuPdfService.nomFichier(bizarre));

        assertTrue(RecuPdfService.recuDisponible(StatutReservation.RESERVEE));
        assertTrue(RecuPdfService.recuDisponible(StatutReservation.RETIREE));
        assertFalse(RecuPdfService.recuDisponible(StatutReservation.ANNULEE));
        assertFalse(RecuPdfService.recuDisponible(StatutReservation.EXPIREE));
    }

    @Test
    void laDateDuJourEstUtiliseeParDefaut() {
        byte[] octets = service.genererRecu(reservation(StatutReservation.RESERVEE));
        assertTrue(octets.length > 1000);
        assertEquals("%PDF-1.4", new String(octets, 0, 8, StandardCharsets.ISO_8859_1));
    }
}
