package com.antigaspi.web.commercant;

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
import org.mockito.ArgumentCaptor;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

/** Commerçants : 2 = boulangerie (2 réservations), 3 = restaurant, 4 = primeur. Client : 5 (Sara). */
class ExportReservationsServletTest {

    private ExportReservationsServlet servlet;
    private HttpServletRequest req;
    private HttpServletResponse resp;
    private HttpSession session;
    private SortieCapturee sortie;

    @BeforeEach
    void preparer() throws Exception {
        JpaUtil.reinitialiserBase();
        servlet = new ExportReservationsServlet();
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

    @Test
    void exportSansFiltre() throws Exception {
        connecter(2L, Role.COMMERCANT);

        servlet.doGet(req, resp);

        verify(resp).setContentType("text/csv; charset=UTF-8");
        verify(resp).setHeader("Cache-Control", "no-store");
        ArgumentCaptor<String> entete = ArgumentCaptor.forClass(String.class);
        verify(resp).setHeader(eq("Content-Disposition"), entete.capture());
        assertTrue(entete.getValue().matches(
                "attachment; filename=\"reservations-boulangerie-al-baraka-\\d{4}-\\d{2}-\\d{2}\\.csv\""), entete.getValue());
        verify(resp).setContentLength(sortie.octets().length);

        String[] lignes = sortie.lignes();
        assertEquals(3, lignes.length); // en-tête + les 2 réservations de la boulangerie
        assertTrue(sortie.texte().contains("A1B2C3"));
        assertTrue(sortie.texte().contains("D4E5F6"));
    }

    @Test
    void exportAppliqueLesMemesFiltresQueLEcran() throws Exception {
        connecter(2L, Role.COMMERCANT);
        when(req.getParameter("statut")).thenReturn("RETIREE");

        servlet.doGet(req, resp);

        assertEquals(2, sortie.lignes().length);
        assertTrue(sortie.texte().contains("D4E5F6"));
        assertFalse(sortie.texte().contains("A1B2C3"));
    }

    @Test
    void exportFiltreParRechercheTextuelle() throws Exception {
        connecter(2L, Role.COMMERCANT);
        when(req.getParameter("q")).thenReturn("viennoiserie");

        servlet.doGet(req, resp);

        assertEquals(2, sortie.lignes().length);
        assertTrue(sortie.texte().contains("A1B2C3"));
    }

    @Test
    void unCommercantNExporteQueSonCommerce() throws Exception {
        connecter(3L, Role.COMMERCANT); // restaurateur

        servlet.doGet(req, resp);

        assertTrue(sortie.texte().contains("G7H8J9"));
        assertFalse(sortie.texte().contains("A1B2C3"));
        assertFalse(sortie.texte().contains("D4E5F6"));
    }

    @Test
    void unFiltreInvalideRedirigeVersLeTableauDeBordSansFichier() throws Exception {
        connecter(2L, Role.COMMERCANT);
        when(req.getParameter("du")).thenReturn("abc");

        servlet.doGet(req, resp);

        verify(session).setAttribute(FlashUtil.ERREUR, "Date invalide (format aaaa-mm-jj)");
        verify(resp).sendRedirect("/antigaspi/commercant/dashboard");
        verify(resp, never()).setContentType(anyString());
        assertEquals(0, sortie.octets().length);
    }

    @Test
    void visiteurNonConnecteEstRenvoyeVersLaConnexion() throws Exception {
        when(req.getSession(false)).thenReturn(null);

        servlet.doGet(req, resp);

        verify(resp).sendRedirect("/antigaspi/login");
        assertEquals(0, sortie.octets().length);
    }

    @Test
    void unAutreRoleEstRefuseAvec403() throws Exception {
        connecter(5L, Role.CLIENT);

        servlet.doGet(req, resp);

        verify(resp).sendError(HttpServletResponse.SC_FORBIDDEN);
        assertEquals(0, sortie.octets().length);
    }

    @Test
    void uncommercantSansCommerceRecoitUnMessage() throws Exception {
        connecter(1L, Role.COMMERCANT); // l'admin (id 1) n'a pas de commerce : cas anormal mais possible

        servlet.doGet(req, resp);

        verify(session).setAttribute(FlashUtil.ERREUR, "Aucun commerce n'est associé à votre compte");
        verify(resp).sendRedirect("/antigaspi/commercant/dashboard");
        assertEquals(0, sortie.octets().length);
    }
}
