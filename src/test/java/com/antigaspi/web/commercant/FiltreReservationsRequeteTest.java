package com.antigaspi.web.commercant;

import com.antigaspi.model.StatutReservation;
import jakarta.servlet.http.HttpServletRequest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class FiltreReservationsRequeteTest {

    private HttpServletRequest req;

    @BeforeEach
    void preparer() {
        req = mock(HttpServletRequest.class);
    }

    private void param(String nom, String valeur) {
        when(req.getParameter(nom)).thenReturn(valeur);
    }

    @Test
    void parametresValides() {
        param("statut", "RETIREE");
        param("du", "2026-11-01");
        param("au", "2026-11-30");
        param("q", "  sara ");

        FiltreReservationsRequete f = FiltreReservationsRequete.lire(req);

        assertTrue(f.getErreurs().isEmpty());
        assertTrue(f.isActif());
        assertEquals("RETIREE", f.getStatut());
        assertEquals("2026-11-01", f.getDu());
        assertEquals("sara", f.getQ());
        assertEquals(StatutReservation.RETIREE, f.getFiltre().getStatut());
        assertEquals(LocalDate.of(2026, 11, 1), f.getFiltre().getDu());
        assertEquals(LocalDate.of(2026, 11, 30), f.getFiltre().getAu());
        assertEquals("sara", f.getFiltre().getQ());
    }

    @Test
    void aucunParametreNeFiltreRien() {
        FiltreReservationsRequete f = FiltreReservationsRequete.lire(req);

        assertFalse(f.isActif());
        assertTrue(f.getErreurs().isEmpty());
        assertEquals("", f.getStatut());
        assertEquals("", f.getQ());
    }

    @Test
    void statutInconnuEstIgnoreAvecUnMessage() {
        param("statut", "PIRATE");

        FiltreReservationsRequete f = FiltreReservationsRequete.lire(req);

        assertEquals(1, f.getErreurs().size());
        assertEquals("Statut invalide", f.getErreurs().get(0));
        assertNull(f.getFiltre().getStatut());
        assertEquals("", f.getStatut());
        assertFalse(f.isActif());
    }

    @Test
    void dateInvalideEstIgnoreeAvecUnSeulMessage() {
        param("du", "31/12/2026");
        param("au", "demain");

        FiltreReservationsRequete f = FiltreReservationsRequete.lire(req);

        assertEquals(1, f.getErreurs().size());
        assertEquals("Date invalide (format aaaa-mm-jj)", f.getErreurs().get(0));
        assertNull(f.getFiltre().getDu());
        assertNull(f.getFiltre().getAu());
        assertEquals("", f.getDu());
    }

    @Test
    void periodeInverseeEstIgnoreeAvecUnMessage() {
        param("du", "2026-12-01");
        param("au", "2026-11-01");

        FiltreReservationsRequete f = FiltreReservationsRequete.lire(req);

        assertEquals(1, f.getErreurs().size());
        assertEquals("La date de début doit être avant la date de fin", f.getErreurs().get(0));
        assertNull(f.getFiltre().getDu());
        assertNull(f.getFiltre().getAu());
        assertEquals("", f.getAu());
    }

    @Test
    void uneSeuleBorneSuffit() {
        param("du", "2026-11-23");

        FiltreReservationsRequete f = FiltreReservationsRequete.lire(req);

        assertTrue(f.getErreurs().isEmpty());
        assertEquals(LocalDate.of(2026, 11, 23), f.getFiltre().getDu());
        assertNull(f.getFiltre().getAu());
        assertTrue(f.isActif());
    }
}
