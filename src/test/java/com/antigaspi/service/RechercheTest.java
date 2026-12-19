package com.antigaspi.service;

import com.antigaspi.dao.JpaUtil;
import com.antigaspi.model.Commerce;
import com.antigaspi.model.Panier;
import com.antigaspi.model.Reservation;
import com.antigaspi.model.Role;
import com.antigaspi.model.StatutReservation;
import com.antigaspi.model.Utilisateur;
import com.antigaspi.service.impl.PanierServiceImpl;
import com.antigaspi.service.impl.ReservationServiceImpl;
import com.antigaspi.service.impl.UtilisateurServiceImpl;
import com.antigaspi.service.recherche.FiltreReservations;
import com.antigaspi.service.recherche.FiltreUtilisateurs;
import com.antigaspi.service.recherche.TexteUtil;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Données de démo.
 * Paniers disponibles : 1 « Panier viennoiseries » (croissants...), 2 « Panier pâtisseries »,
 * 3 « Panier plat du jour », 4 « Panier surprise dîner », 5 « Cagette de saison ».
 * Commerces : 1 Boulangerie Al Baraka, 2 Restaurant Dar Zitoun, 3 Primeur Les Délices (tous à Casablanca).
 * Réservations commerce 1 : R1 (24/11, RESERVEE, A1B2C3, Sara Alaoui, viennoiseries),
 * R2 (23/11, RETIREE, D4E5F6, Sara Alaoui, pâtisseries). Commerce 2 : R3 (23/11, RETIREE, G7H8J9, Karim),
 * R4 (22/11, ANNULEE, K2L3M4, Karim, dîner).
 */
class RechercheTest {

    private PanierService paniers;
    private ReservationService reservations;
    private UtilisateurService utilisateurs;

    @BeforeEach
    void preparer() {
        JpaUtil.reinitialiserBase();
        paniers = new PanierServiceImpl();
        reservations = new ReservationServiceImpl();
        utilisateurs = new UtilisateurServiceImpl();
    }

    private static List<Long> ids(List<Panier> liste) {
        return liste.stream().map(Panier::getId).sorted().toList();
    }

    private static List<String> codes(List<Reservation> liste) {
        return liste.stream().map(Reservation::getCodeRetrait).sorted().toList();
    }

    private static List<String> emails(List<Utilisateur> liste) {
        return liste.stream().map(Utilisateur::getEmail).sorted().toList();
    }

    // ---------------------------------------------------------------- TexteUtil

    @Test
    void texteUtilIgnoreCasseEtAccents() {
        assertEquals("patisseries", TexteUtil.simplifier("  Pâtisseries "));
        assertEquals("", TexteUtil.simplifier(null));
        assertTrue(TexteUtil.contientTousLesMots("Panier pâtisseries du jour", "PATISSERIE jour"));
        assertFalse(TexteUtil.contientTousLesMots("Panier pâtisseries", "patisserie viande"));
        assertTrue(TexteUtil.contientTousLesMots("n'importe quoi", "   ")); // requête vide : tout passe
    }

    // ------------------------------------------------------------ catalogue

    @Test
    void catalogueRechercheDansLeTitreLaDescriptionEtLeNomDuCommerce() {
        assertEquals(List.of(1L), ids(paniers.rechercher(null, null, null, "croissant", null)));      // description
        assertEquals(List.of(1L, 2L), ids(paniers.rechercher(null, null, null, "BOULANGERIE", null))); // commerce
        assertEquals(List.of(1L, 2L, 3L, 4L), ids(paniers.rechercher(null, null, null, "panier", null))); // titre
        assertEquals(List.of(5L), ids(paniers.rechercher(null, null, null, "saison", null)));
    }

    @Test
    void catalogueRechercheIgnoreLesAccentsEtExigeTousLesMots() {
        assertEquals(List.of(2L), ids(paniers.rechercher(null, null, null, "patisserie", null)));
        assertEquals(List.of(4L), ids(paniers.rechercher(null, null, null, "panier surprise", null)));
        assertEquals(List.of(4L), ids(paniers.rechercher(null, null, null, "diner", null)));
        assertTrue(paniers.rechercher(null, null, null, "panier cagette", null).isEmpty());
    }

    @Test
    void catalogueRechercheTraiteLesCaracteresSpeciauxCommeDuTexte() {
        assertTrue(paniers.rechercher(null, null, null, "%", null).isEmpty());
        assertTrue(paniers.rechercher(null, null, null, "_", null).isEmpty());
        assertTrue(paniers.rechercher(null, null, null, "zzz", null).isEmpty());
    }

    @Test
    void catalogueSansCritereRetourneTousLesPaniersDisponibles() {
        assertEquals(5, paniers.rechercher(null, null, null, null, null).size());
        assertEquals(5, paniers.rechercher(null, null, null, "   ", "  ").size());
        // l'ancienne méthode à 3 paramètres continue de fonctionner
        assertEquals(5, paniers.rechercher(null, null, null).size());
    }

    @Test
    void catalogueCombineMotCleCategoriePrixEtTri() {
        assertEquals(List.of(4L), ids(paniers.rechercher("Restaurant", null, null, "surprise", null)));
        List<Panier> triesParPrix = paniers.rechercher(null, null, "prix", "panier", null);
        assertEquals(1L, triesParPrix.get(0).getId());                          // 20 DH
        assertEquals(3L, triesParPrix.get(triesParPrix.size() - 1).getId());    // 35 DH
        assertEquals(List.of(1L), ids(paniers.rechercher(null, new BigDecimal("20"), null, "panier", null)));
    }

    @Test
    void catalogueFiltreParVilleEtListeLesVilles() {
        assertEquals(List.of("Casablanca"), paniers.listerVilles());
        assertEquals(5, paniers.rechercher(null, null, null, null, "casablanca").size());
        assertTrue(paniers.rechercher(null, null, null, null, "Rabat").isEmpty());

        // un commerce à Rabat publie un panier
        Utilisateur marchand = new Utilisateur();
        marchand.setNom("Test");
        marchand.setPrenom("Marchand");
        marchand.setEmail("rabat@test.ma");
        Commerce commerce = new Commerce();
        commerce.setNom("Epicerie du Bouregreg");
        commerce.setAdresse("1 rue Test");
        commerce.setVille("Rabat");
        commerce.setCategorie("Epicerie");
        Utilisateur cree = utilisateurs.creerCommercant(marchand, "motdepasse1", commerce);

        Panier p = new Panier();
        p.setTitre("Panier epicerie");
        p.setCategorie("Epicerie");
        p.setPrixInitial(new BigDecimal("30"));
        p.setPrixReduit(new BigDecimal("10"));
        p.setQuantiteTotale(2);
        p.setDateDebutRetrait(LocalDateTime.now());
        p.setDateFinRetrait(LocalDateTime.now().plusDays(1));
        paniers.creer(p, cree.getId());

        assertEquals(List.of("Casablanca", "Rabat"), paniers.listerVilles());
        assertEquals(1, paniers.rechercher(null, null, null, null, "RABAT").size());
        assertEquals(5, paniers.rechercher(null, null, null, null, "Casablanca").size());
        assertEquals(6, paniers.rechercher(null, null, null, null, null).size());
        assertEquals(1, paniers.rechercher(null, null, null, "bouregreg", "rabat").size());
        assertTrue(paniers.rechercher(null, null, null, "bouregreg", "casablanca").isEmpty());
    }

    // ------------------------------------------------- réservations du commerçant

    @Test
    void reservationsFiltreParStatut() {
        List<Reservation> boulangerie = reservations.listerParCommerce(1L);
        assertEquals(List.of("A1B2C3"), codes(new FiltreReservations(StatutReservation.RESERVEE, null, null, null).appliquer(boulangerie)));
        assertEquals(List.of("D4E5F6"), codes(new FiltreReservations(StatutReservation.RETIREE, null, null, null).appliquer(boulangerie)));
        assertTrue(new FiltreReservations(StatutReservation.EXPIREE, null, null, null).appliquer(boulangerie).isEmpty());
    }

    @Test
    void reservationsFiltreParPeriodeBornesIncluses() {
        List<Reservation> boulangerie = reservations.listerParCommerce(1L);
        assertEquals(List.of("A1B2C3"), codes(new FiltreReservations(null, LocalDate.of(2026, 11, 24), null, null).appliquer(boulangerie)));
        assertEquals(List.of("D4E5F6"), codes(new FiltreReservations(null, null, LocalDate.of(2026, 11, 23), null).appliquer(boulangerie)));
        assertEquals(List.of("D4E5F6"), codes(new FiltreReservations(null, LocalDate.of(2026, 11, 23), LocalDate.of(2026, 11, 23), null).appliquer(boulangerie)));
        assertEquals(2, new FiltreReservations(null, LocalDate.of(2026, 11, 1), LocalDate.of(2026, 11, 30), null).appliquer(boulangerie).size());
        assertTrue(new FiltreReservations(null, LocalDate.of(2027, 1, 1), null, null).appliquer(boulangerie).isEmpty());
    }

    @Test
    void reservationsRechercheParCodeClientOuPanier() {
        List<Reservation> boulangerie = reservations.listerParCommerce(1L);
        assertEquals(List.of("A1B2C3"), codes(new FiltreReservations(null, null, null, "a1b2").appliquer(boulangerie)));       // code partiel, casse libre
        assertEquals(List.of("A1B2C3", "D4E5F6"), codes(new FiltreReservations(null, null, null, "SARA").appliquer(boulangerie)));    // prénom
        assertEquals(List.of("A1B2C3", "D4E5F6"), codes(new FiltreReservations(null, null, null, "alaoui").appliquer(boulangerie))); // nom
        assertEquals(2, new FiltreReservations(null, null, null, "sara@antigaspi").appliquer(boulangerie).size());                    // email
        assertEquals(List.of("A1B2C3"), codes(new FiltreReservations(null, null, null, "viennoiserie").appliquer(boulangerie)));     // panier
        assertEquals(List.of("D4E5F6"), codes(new FiltreReservations(null, null, null, "sara patisserie").appliquer(boulangerie)));   // mots et accents
        assertTrue(new FiltreReservations(null, null, null, "karim").appliquer(boulangerie).isEmpty());
    }

    @Test
    void reservationsCombineLesCriteres() {
        List<Reservation> restaurant = reservations.listerParCommerce(2L);
        FiltreReservations filtre = new FiltreReservations(StatutReservation.ANNULEE, LocalDate.of(2026, 11, 22), null, "diner");
        assertTrue(filtre.estActif());
        assertEquals(List.of("K2L3M4"), codes(filtre.appliquer(restaurant)));
        assertTrue(new FiltreReservations(StatutReservation.RETIREE, null, null, "diner").appliquer(restaurant).isEmpty());
    }

    @Test
    void aucunFiltreGardeToutEtNEstPasActif() {
        List<Reservation> boulangerie = reservations.listerParCommerce(1L);
        FiltreReservations aucun = FiltreReservations.aucun();
        assertFalse(aucun.estActif());
        assertEquals(boulangerie.size(), aucun.appliquer(boulangerie).size());
        assertFalse(new FiltreReservations(null, null, null, "   ").estActif()); // texte vide = pas de filtre
    }

    // ------------------------------------------------------------- utilisateurs

    @Test
    void utilisateursFiltreParRole() {
        List<Utilisateur> tous = utilisateurs.listerTous();
        assertEquals(List.of("admin@antigaspi.ma"), emails(new FiltreUtilisateurs(Role.ADMIN, null).appliquer(tous)));
        assertEquals(3, new FiltreUtilisateurs(Role.COMMERCANT, null).appliquer(tous).size());
        assertEquals(2, new FiltreUtilisateurs(Role.CLIENT, null).appliquer(tous).size());
    }

    @Test
    void utilisateursRechercheParPrenomNomOuEmail() {
        List<Utilisateur> tous = utilisateurs.listerTous();
        assertEquals(List.of("sara@antigaspi.ma"), emails(new FiltreUtilisateurs(null, "sara").appliquer(tous)));
        assertEquals(List.of("sara@antigaspi.ma"), emails(new FiltreUtilisateurs(null, "alaoui sara").appliquer(tous)));
        assertEquals(List.of("restaurant@antigaspi.ma"), emails(new FiltreUtilisateurs(null, "FATIMA").appliquer(tous)));
        assertEquals(6, new FiltreUtilisateurs(null, "antigaspi").appliquer(tous).size());   // tous ont cet email
        assertEquals(List.of("karim@antigaspi.ma"), emails(new FiltreUtilisateurs(Role.CLIENT, "karim").appliquer(tous)));
        assertTrue(new FiltreUtilisateurs(Role.ADMIN, "karim").appliquer(tous).isEmpty());
        assertFalse(FiltreUtilisateurs.aucun().estActif());
        assertEquals(6, FiltreUtilisateurs.aucun().appliquer(tous).size());
    }
}
