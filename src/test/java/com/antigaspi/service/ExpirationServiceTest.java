package com.antigaspi.service;

import com.antigaspi.dao.JpaUtil;
import com.antigaspi.dao.PanierDao;
import com.antigaspi.dao.ReservationDao;
import com.antigaspi.dao.UtilisateurDao;
import com.antigaspi.dao.impl.PanierDaoImpl;
import com.antigaspi.dao.impl.ReservationDaoImpl;
import com.antigaspi.dao.impl.UtilisateurDaoImpl;
import com.antigaspi.model.Panier;
import com.antigaspi.model.Reservation;
import com.antigaspi.model.StatutPanier;
import com.antigaspi.model.StatutReservation;
import com.antigaspi.service.impl.ReservationServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Tests de l'expiration (B3.5) et du planificateur.
 * Jeu de données (data.sql) : réservation 1 = Sara sur le panier 1 (RESERVEE, quantité 1, stock 4/5),
 * panier 6 déjà EXPIRE (stock 2/2). Les dates des paniers sont modifiées dans les tests pour simuler le temps.
 */
class ExpirationServiceTest {

    private ReservationService service;
    private PanierDao panierDao;
    private ReservationDao reservationDao;

    @BeforeEach
    void preparer() {
        JpaUtil.reinitialiserBase();
        service = new ReservationServiceImpl();
        panierDao = new PanierDaoImpl();
        reservationDao = new ReservationDaoImpl();
    }

    /** Fait passer la fin de retrait du panier dans le passé (hier). */
    private void perimer(long panierId) {
        Panier p = panierDao.findById(panierId).orElseThrow();
        p.setDateDebutRetrait(LocalDateTime.now().minusDays(2));
        p.setDateFinRetrait(LocalDateTime.now().minusDays(1));
        panierDao.save(p);
    }

    private Panier panier(long id) {
        return panierDao.findById(id).orElseThrow();
    }

    private StatutReservation statutReservation(long id) {
        return reservationDao.findById(id).orElseThrow().getStatut();
    }

    @Test
    void uneReservationHorsFenetrePasseAExpireeEtRendSonStock() {
        perimer(1L);

        int nb = service.expirerReservations();

        assertEquals(1, nb);
        assertEquals(StatutReservation.EXPIREE, statutReservation(1L));
        assertEquals(5, panier(1L).getQuantiteRestante()); // 4 + 1
        assertEquals(StatutPanier.EXPIRE, panier(1L).getStatut());
    }

    @Test
    void uneReservationDansSaFenetreNEstPasTouchee() {
        int nb = service.expirerReservations();

        assertEquals(0, nb);
        assertEquals(StatutReservation.RESERVEE, statutReservation(1L));
        assertEquals(4, panier(1L).getQuantiteRestante());
        assertEquals(StatutPanier.DISPONIBLE, panier(1L).getStatut());
    }

    @Test
    void uneReservationDejaTraiteeNEstPasTraiteeDeuxFois() {
        perimer(1L);

        assertEquals(1, service.expirerReservations());
        assertEquals(0, service.expirerReservations());

        assertEquals(5, panier(1L).getQuantiteRestante(), "le stock ne doit être rendu qu'une seule fois");
    }

    @Test
    void lesReservationsRetireesOuAnnuleesNeSontPasConcernees() {
        perimer(2L); // panier 2 : réservation 2 RETIREE
        perimer(4L); // panier 4 : réservation 4 ANNULEE

        assertEquals(0, service.expirerReservations());
        assertEquals(StatutReservation.RETIREE, statutReservation(2L));
        assertEquals(StatutReservation.ANNULEE, statutReservation(4L));
    }

    @Test
    void unPanierPerimeSansReservationPasseAExpire() {
        perimer(5L);

        service.expirerReservations();

        assertEquals(StatutPanier.EXPIRE, panier(5L).getStatut());
        assertEquals(StatutPanier.DISPONIBLE, panier(3L).getStatut(), "les autres paniers ne bougent pas");
    }

    @Test
    void unPanierEpuisePerimePasseAExpire() {
        Panier p = panier(4L);
        p.setQuantiteRestante(0);
        p.setStatut(StatutPanier.EPUISE);
        panierDao.save(p);
        perimer(4L);

        service.expirerReservations();

        assertEquals(StatutPanier.EXPIRE, panier(4L).getStatut());
    }

    @Test
    void uneReservationSurLePanier6DejaExpirePasseAExpireeEtRendSonStock() {
        // Le panier 6 est déjà périmé dans data.sql : on y ajoute une réservation encore RESERVEE
        Panier p6 = panier(6L);
        p6.setQuantiteRestante(1);
        panierDao.save(p6);

        UtilisateurDao utilisateurDao = new UtilisateurDaoImpl();
        Reservation r = new Reservation();
        r.setPanier(panier(6L));
        r.setUtilisateur(utilisateurDao.findById(5L).orElseThrow());
        r.setQuantite(1);
        r.setCodeRetrait("Z9Y8X7");
        r.setStatut(StatutReservation.RESERVEE);
        Reservation enregistree = reservationDao.save(r);

        int nb = service.expirerReservations();

        assertEquals(1, nb);
        assertEquals(StatutReservation.EXPIREE, statutReservation(enregistree.getId()));
        assertEquals(2, panier(6L).getQuantiteRestante());
        assertEquals(StatutPanier.EXPIRE, panier(6L).getStatut());
    }

    // ------------------------------------------------------- planificateur

    @Test
    void lePlanificateurAppelleLeService() {
        ReservationService faux = mock(ReservationService.class);
        when(faux.expirerReservations()).thenReturn(3);

        ExpirationJob.executer(faux);

        verify(faux).expirerReservations();
    }

    @Test
    void unEchecDuServiceNeFaitPasPlanterLePlanificateur() {
        ReservationService faux = mock(ReservationService.class);
        when(faux.expirerReservations()).thenThrow(new RuntimeException("base indisponible"));

        // Une exception qui remonterait arrêterait définitivement scheduleAtFixedRate
        assertDoesNotThrow(() -> ExpirationJob.executer(faux));
    }
}
