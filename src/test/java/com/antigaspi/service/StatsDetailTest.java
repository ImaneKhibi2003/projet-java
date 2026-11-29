package com.antigaspi.service;

import com.antigaspi.dao.JpaUtil;
import com.antigaspi.dao.impl.CommerceDaoImpl;
import com.antigaspi.dao.impl.PanierDaoImpl;
import com.antigaspi.dao.impl.ReservationDaoImpl;
import com.antigaspi.dao.impl.RetraitDaoImpl;
import com.antigaspi.dao.impl.UtilisateurDaoImpl;
import com.antigaspi.exception.BusinessException;
import com.antigaspi.model.Panier;
import com.antigaspi.model.Reservation;
import com.antigaspi.model.StatutReservation;
import com.antigaspi.service.dto.ImpactStats;
import com.antigaspi.service.dto.LigneTopPanier;
import com.antigaspi.service.dto.StatsDetail;
import com.antigaspi.service.impl.StatsServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneId;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Horloge fixée au 24/11/2026 : les tests ne dépendent pas de la date du jour.
 * Données de démo : R1 (24/11, RESERVEE, commerce 1), R2 (23/11, RETIREE, 1 x panier 80->30, commerce 1),
 * R3 (23/11, RETIREE, 2 x panier 100->35, commerce 2), R4 (22/11, ANNULEE, commerce 2).
 */
class StatsDetailTest {

    private static final ZoneId UTC = ZoneId.of("UTC");

    private StatsService service;

    private static StatsService serviceAu(String jour) {
        Clock horloge = Clock.fixed(Instant.parse(jour + "T12:00:00Z"), UTC);
        return new StatsServiceImpl(new UtilisateurDaoImpl(), new CommerceDaoImpl(), new PanierDaoImpl(),
                new ReservationDaoImpl(), new RetraitDaoImpl(), horloge);
    }

    @BeforeEach
    void preparer() {
        JpaUtil.reinitialiserBase();
        service = serviceAu("2026-11-24");
    }

    private static int compteDuJour(StatsDetail detail, String jour) {
        int index = detail.getJours().indexOf(jour);
        assertTrue(index >= 0, "jour absent : " + jour);
        return detail.getReservationsParJour().get(index);
    }

    private static void assertMontant(String attendu, BigDecimal reel) {
        assertEquals(0, new BigDecimal(attendu).compareTo(reel), "montant attendu " + attendu + " mais " + reel);
    }

    // ------------------------------------------------------------ fenêtre de 14 jours

    @Test
    void lesQuatorzeDerniersJoursVontDuPlusAncienAuPlusRecent() {
        StatsDetail d = service.statsDetailAdmin();
        assertEquals(14, d.getJours().size());
        assertEquals(14, d.getReservationsParJour().size());
        assertEquals("11/11", d.getJours().get(0));
        assertEquals("24/11", d.getJours().get(13));
    }

    @Test
    void lesReservationsSontComptabiliseesParJour() {
        StatsDetail d = service.statsDetailAdmin();
        assertEquals(1, compteDuJour(d, "22/11"));
        assertEquals(2, compteDuJour(d, "23/11"));
        assertEquals(1, compteDuJour(d, "24/11"));
        assertEquals(0, compteDuJour(d, "21/11"));
        assertEquals(4, d.getReservationsParJour().stream().mapToInt(Integer::intValue).sum());
    }

    @Test
    void lesReservationsHorsFenetreNeSontPasCompteesMaisRestentDansLesStatuts() {
        StatsDetail d = serviceAu("2026-12-24").statsDetailAdmin(); // un mois plus tard
        assertEquals(0, d.getReservationsParJour().stream().mapToInt(Integer::intValue).sum());
        assertEquals(1, d.getRepartitionStatuts().get("RESERVEE"));
    }

    // ------------------------------------------------------------ par commerçant

    @Test
    void detailDeLaBoulangerie() {
        StatsDetail d = service.statsDetailCommercant(2L);

        assertEquals(1, compteDuJour(d, "23/11"));
        assertEquals(1, compteDuJour(d, "24/11"));
        assertEquals(1, d.getRepartitionStatuts().get("RESERVEE"));
        assertEquals(1, d.getRepartitionStatuts().get("RETIREE"));

        assertEquals(1, d.getTopPaniers().size());
        LigneTopPanier top = d.getTopPaniers().get(0);
        assertEquals("Panier pâtisseries", top.getTitre());
        assertEquals(1, top.getQuantiteRetiree());
        assertMontant("30", top.getChiffreAffaires());

        ImpactStats impact = d.getImpact();
        assertEquals(1, impact.getRepasSauves());
        assertMontant("50", impact.getEconomies()); // 80 - 30
    }

    @Test
    void detailDuRestaurantIgnoreLesReservationsAnnuleesDansLeTop() {
        StatsDetail d = service.statsDetailCommercant(3L);

        assertEquals(1, d.getRepartitionStatuts().get("RETIREE"));
        assertEquals(1, d.getRepartitionStatuts().get("ANNULEE"));
        assertEquals(1, d.getTopPaniers().size());
        assertEquals(2, d.getTopPaniers().get(0).getQuantiteRetiree());
        assertMontant("70", d.getTopPaniers().get(0).getChiffreAffaires());

        ImpactStats impact = d.getImpact();
        assertEquals(2, impact.getRepasSauves());
        assertMontant("130", impact.getEconomies()); // (100 - 35) x 2
        assertEquals(4.0, impact.getKgSauves(), 0.0001);
        assertEquals(10.0, impact.getCo2EviteKg(), 0.0001);
    }

    @Test
    void detailDunCommerceSansRetraitEstVide() {
        StatsDetail d = service.statsDetailCommercant(4L);
        assertTrue(d.getTopPaniers().isEmpty());
        assertEquals(0, d.getImpact().getRepasSauves());
        assertMontant("0", d.getImpact().getEconomies());
    }

    @Test
    void detailRefuseUnUtilisateurSansCommerce() {
        BusinessException e = assertThrows(BusinessException.class, () -> service.statsDetailCommercant(5L));
        assertEquals("Aucun commerce n'est associé à votre compte", e.getMessage());
    }

    // ------------------------------------------------------------ plateforme

    @Test
    void detailAdminAgregeTousLesCommerces() {
        StatsDetail d = service.statsDetailAdmin();

        assertEquals(List.of("RESERVEE", "RETIREE", "ANNULEE", "EXPIREE"), List.copyOf(d.getRepartitionStatuts().keySet()));
        assertEquals(1, d.getRepartitionStatuts().get("RESERVEE"));
        assertEquals(2, d.getRepartitionStatuts().get("RETIREE"));
        assertEquals(1, d.getRepartitionStatuts().get("ANNULEE"));
        assertEquals(0, d.getRepartitionStatuts().get("EXPIREE"));

        // classement : quantité décroissante (2 plats du jour avant 1 pâtisserie)
        assertEquals(2, d.getTopPaniers().size());
        assertEquals("Panier plat du jour", d.getTopPaniers().get(0).getTitre());
        assertEquals("Panier pâtisseries", d.getTopPaniers().get(1).getTitre());

        assertEquals(3, d.getImpact().getRepasSauves());
        assertMontant("180", d.getImpact().getEconomies());
        assertEquals(6.0, d.getImpact().getKgSauves(), 0.0001);
        assertEquals(15.0, d.getImpact().getCo2EviteKg(), 0.0001);
    }

    // ------------------------------------------------------------ client

    @Test
    void impactDunClient() {
        ImpactStats sara = service.impactClient(5L);
        assertEquals(1, sara.getRepasSauves());
        assertMontant("50", sara.getEconomies());

        ImpactStats karim = service.impactClient(6L);
        assertEquals(2, karim.getRepasSauves());
        assertMontant("130", karim.getEconomies());
    }

    @Test
    void impactDunUtilisateurSansRetraitEstNul() {
        ImpactStats admin = service.impactClient(1L);
        assertEquals(0, admin.getRepasSauves());
        assertEquals(0.0, admin.getKgSauves(), 0.0001);
        assertEquals(0.0, admin.getCo2EviteKg(), 0.0001);
        assertMontant("0", admin.getEconomies());
    }

    // ------------------------------------------------------------ ImpactCalculator seul

    @Test
    void impactCalculatorIgnoreLesReservationsNonRetirees() {
        Panier panier = new Panier();
        panier.setPrixInitial(new BigDecimal("50"));
        panier.setPrixReduit(new BigDecimal("20"));

        Reservation retiree = reservation(panier, 3, StatutReservation.RETIREE);
        Reservation annulee = reservation(panier, 5, StatutReservation.ANNULEE);
        Reservation enCours = reservation(panier, 2, StatutReservation.RESERVEE);

        ImpactStats impact = ImpactCalculator.calculer(List.of(retiree, annulee, enCours));

        assertEquals(3, impact.getRepasSauves());
        assertEquals(3 * ImpactCalculator.KG_PAR_PANIER, impact.getKgSauves(), 0.0001);
        assertEquals(3 * ImpactCalculator.KG_PAR_PANIER * ImpactCalculator.CO2_PAR_KG, impact.getCo2EviteKg(), 0.0001);
        assertMontant("90", impact.getEconomies()); // (50 - 20) x 3
        assertEquals(0, ImpactCalculator.calculer(List.of()).getRepasSauves());
    }

    private static Reservation reservation(Panier panier, int quantite, StatutReservation statut) {
        Reservation r = new Reservation();
        r.setPanier(panier);
        r.setQuantite(quantite);
        r.setStatut(statut);
        return r;
    }
}
