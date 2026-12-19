package com.antigaspi.web.reservation;

import com.antigaspi.dao.JpaUtil;
import com.antigaspi.model.Role;
import com.antigaspi.model.Utilisateur;
import com.antigaspi.web.FlashUtil;
import com.antigaspi.web.SortieCapturee;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

/**
 * Données de démo : Sara (5) a la réservation 1 (RESERVEE, A1B2C3) et la 2 (RETIREE, D4E5F6) ;
 * Karim (6) a la 3 (RETIREE) et la 4 (ANNULEE, K2L3M4).
 */
class RecuServletTest {

    private RecuServlet servlet;
    private HttpServletRequest req;
    private HttpServletResponse resp;
    private HttpSession session;
    private SortieCapturee sortie;

    @BeforeEach
    void preparer() throws Exception {
        JpaUtil.reinitialiserBase();
        servlet = new RecuServlet();
        req = mock(HttpServletRequest.class);
        resp = mock(HttpServletResponse.class);
        session = mock(HttpSession.class);
        sortie = new SortieCapturee();
        when(req.getContextPath()).thenReturn("/antigaspi");
        when(resp.getOutputStream()).thenReturn(sortie);
    }

    private void connecter(long id, Role role) {
        Utilisateur u = new Utilisateur();
        u.setId(id);
        u.setRole(role);
        when(session.getAttribute("utilisateur")).thenReturn(u);
        when(req.getSession(false)).thenReturn(session);
        when(req.getSession()).thenReturn(session);
    }

    private String contenu() {
        return new String(sortie.octets(), StandardCharsets.ISO_8859_1);
    }

    @Test
    void unClientTelechargeLeRecuDeSaReservationEnCours() throws Exception {
        connecter(5L, Role.CLIENT);
        when(req.getParameter("reservationId")).thenReturn("1");

        servlet.doGet(req, resp);

        verify(resp).setContentType("application/pdf");
        verify(resp).setHeader("Content-Disposition", "attachment; filename=\"recu-A1B2C3.pdf\"");
        verify(resp).setHeader("Cache-Control", "no-store");
        verify(resp).setContentLength(sortie.octets().length);
        assertTrue(contenu().startsWith("%PDF-1.4"));
        assertTrue(contenu().endsWith("%%EOF\n"));
        assertTrue(contenu().contains("(A1B2C3)"));
        assertTrue(contenu().contains("(Panier viennoiseries)"));
        assertTrue(contenu().contains("(Re\\347u de r\\351servation)"));
    }

    @Test
    void unClientTelechargeLeRecuDUneReservationRetiree() throws Exception {
        connecter(5L, Role.CLIENT);
        when(req.getParameter("reservationId")).thenReturn("2");

        servlet.doGet(req, resp);

        verify(resp).setHeader("Content-Disposition", "attachment; filename=\"recu-D4E5F6.pdf\"");
        assertTrue(contenu().contains("(Re\\347u de retrait)"));
    }

    @Test
    void laReservationDUnAutreClientEstIntrouvable() throws Exception {
        connecter(6L, Role.CLIENT); // Karim demande la réservation 1, qui est celle de Sara
        when(req.getParameter("reservationId")).thenReturn("1");

        servlet.doGet(req, resp);

        verify(resp).sendError(HttpServletResponse.SC_NOT_FOUND);
        verify(resp, never()).setContentType(anyString());
        assertEquals(0, sortie.octets().length);
    }

    @Test
    void uneReservationInconnueOuUnIdentifiantInvalideDonne404() throws Exception {
        connecter(5L, Role.CLIENT);

        when(req.getParameter("reservationId")).thenReturn("9999");
        servlet.doGet(req, resp);

        when(req.getParameter("reservationId")).thenReturn("abc");
        servlet.doGet(req, resp);

        when(req.getParameter("reservationId")).thenReturn(null);
        servlet.doGet(req, resp);

        verify(resp, times(3)).sendError(HttpServletResponse.SC_NOT_FOUND);
        assertEquals(0, sortie.octets().length);
    }

    @Test
    void uneReservationAnnuleeNAPasDeRecu() throws Exception {
        connecter(6L, Role.CLIENT); // la réservation 4 de Karim est annulée
        when(req.getParameter("reservationId")).thenReturn("4");

        servlet.doGet(req, resp);

        verify(session).setAttribute(FlashUtil.ERREUR,
                "Aucun reçu n'est disponible pour une réservation annulée ou expirée");
        verify(resp).sendRedirect("/antigaspi/client/reservations");
        verify(resp, never()).setContentType(anyString());
        assertEquals(0, sortie.octets().length);
    }

    @Test
    void visiteurNonConnecteEstRenvoyeVersLaConnexion() throws Exception {
        when(req.getSession(false)).thenReturn(null);
        when(req.getParameter("reservationId")).thenReturn("1");

        servlet.doGet(req, resp);

        verify(resp).sendRedirect("/antigaspi/login");
        assertEquals(0, sortie.octets().length);
    }

    @Test
    void seulUnClientPeutTelechargerUnRecu() throws Exception {
        connecter(2L, Role.COMMERCANT);
        when(req.getParameter("reservationId")).thenReturn("1");

        servlet.doGet(req, resp);

        verify(resp).sendError(HttpServletResponse.SC_FORBIDDEN);
        assertEquals(0, sortie.octets().length);
    }
}
