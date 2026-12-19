package com.antigaspi.web.admin;

import com.antigaspi.model.Role;
import jakarta.servlet.http.HttpServletRequest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class FiltreUtilisateursRequeteTest {

    private HttpServletRequest req;

    @BeforeEach
    void preparer() {
        req = mock(HttpServletRequest.class);
    }

    @Test
    void roleEtRechercheValides() {
        when(req.getParameter("role")).thenReturn("COMMERCANT");
        when(req.getParameter("q")).thenReturn(" fatima ");

        FiltreUtilisateursRequete f = FiltreUtilisateursRequete.lire(req);

        assertTrue(f.getErreurs().isEmpty());
        assertTrue(f.isActif());
        assertEquals("COMMERCANT", f.getRole());
        assertEquals("fatima", f.getQ());
        assertEquals(Role.COMMERCANT, f.getFiltre().getRole());
    }

    @Test
    void aucunParametreNeFiltreRien() {
        FiltreUtilisateursRequete f = FiltreUtilisateursRequete.lire(req);
        assertFalse(f.isActif());
        assertTrue(f.getErreurs().isEmpty());
    }

    @Test
    void roleInconnuEstIgnoreAvecUnMessage() {
        when(req.getParameter("role")).thenReturn("SUPERUTILISATEUR");

        FiltreUtilisateursRequete f = FiltreUtilisateursRequete.lire(req);

        assertEquals(1, f.getErreurs().size());
        assertEquals("Rôle invalide", f.getErreurs().get(0));
        assertNull(f.getFiltre().getRole());
        assertEquals("", f.getRole());
        assertFalse(f.isActif());
    }
}
