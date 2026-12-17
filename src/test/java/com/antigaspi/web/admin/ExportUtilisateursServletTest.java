package com.antigaspi.web.admin;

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

class ExportUtilisateursServletTest {

    private ExportUtilisateursServlet servlet;
    private HttpServletRequest req;
    private HttpServletResponse resp;
    private HttpSession session;
    private SortieCapturee sortie;

    @BeforeEach
    void preparer() throws Exception {
        JpaUtil.reinitialiserBase();
        servlet = new ExportUtilisateursServlet();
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
    void exportDeTousLesUtilisateursSansMotDePasse() throws Exception {
        connecter(1L, Role.ADMIN);

        servlet.doGet(req, resp);

        verify(resp).setContentType("text/csv; charset=UTF-8");
        ArgumentCaptor<String> entete = ArgumentCaptor.forClass(String.class);
        verify(resp).setHeader(eq("Content-Disposition"), entete.capture());
        assertTrue(entete.getValue().matches("attachment; filename=\"utilisateurs-\\d{4}-\\d{2}-\\d{2}\\.csv\""),
                entete.getValue());
        assertEquals(7, sortie.lignes().length); // en-tête + 6 utilisateurs
        assertFalse(sortie.texte().contains("$2a$"));
    }

    @Test
    void exportAppliqueLeFiltreParRole() throws Exception {
        connecter(1L, Role.ADMIN);
        when(req.getParameter("role")).thenReturn("COMMERCANT");

        servlet.doGet(req, resp);

        assertEquals(4, sortie.lignes().length); // en-tête + 3 commerçants
        assertFalse(sortie.texte().contains("sara@antigaspi.ma"));
    }

    @Test
    void exportAppliqueLaRecherche() throws Exception {
        connecter(1L, Role.ADMIN);
        when(req.getParameter("q")).thenReturn("sara");

        servlet.doGet(req, resp);

        assertEquals(2, sortie.lignes().length);
        assertTrue(sortie.texte().contains("sara@antigaspi.ma"));
    }

    @Test
    void unRoleInvalideRedirigeVersLeTableauDeBordSansFichier() throws Exception {
        connecter(1L, Role.ADMIN);
        when(req.getParameter("role")).thenReturn("XYZ");

        servlet.doGet(req, resp);

        verify(session).setAttribute(FlashUtil.ERREUR, "Rôle invalide");
        verify(resp).sendRedirect("/antigaspi/admin/dashboard");
        verify(resp, never()).setContentType(anyString());
        assertEquals(0, sortie.octets().length);
    }

    @Test
    void seulUnAdminPeutExporter() throws Exception {
        connecter(5L, Role.CLIENT);

        servlet.doGet(req, resp);

        verify(resp).sendError(HttpServletResponse.SC_FORBIDDEN);
        assertEquals(0, sortie.octets().length);

        when(req.getSession(false)).thenReturn(null);
        servlet.doGet(req, resp);
        verify(resp).sendRedirect("/antigaspi/login");
    }
}
