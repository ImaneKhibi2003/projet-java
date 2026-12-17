package com.antigaspi.web.admin;

import com.antigaspi.dao.JpaUtil;
import com.antigaspi.model.Utilisateur;
import com.antigaspi.web.RequeteSimulee;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.verify;

/** Données de démo : 6 utilisateurs (1 admin, 3 commerçants dont Fatima, 2 clients dont Sara et Karim). */
class AdminDashboardServletTest {

    private final AdminDashboardServlet servlet = new AdminDashboardServlet();
    private RequeteSimulee r;

    @BeforeEach
    void preparer() {
        JpaUtil.reinitialiserBase();
        r = new RequeteSimulee();
    }

    @SuppressWarnings("unchecked")
    private List<Utilisateur> utilisateurs() {
        return (List<Utilisateur>) r.attributs.get("utilisateurs");
    }

    @Test
    void sansFiltreAfficheTousLesUtilisateursEtLesStatistiques() throws Exception {
        servlet.doGet(r.req, r.resp);

        verify(r.req).getRequestDispatcher("/WEB-INF/views/admin/dashboard.jsp");
        verify(r.dispatcher).forward(r.req, r.resp);
        assertNotNull(r.attributs.get("stats"));
        assertEquals(6, utilisateurs().size());
        assertEquals(6, r.attributs.get("nbUtilisateursTotal"));
        assertFalse(r.attribut("filtre", FiltreUtilisateursRequete.class).isActif());
    }

    @Test
    void leFiltreParRole() throws Exception {
        r.parametre("role", "COMMERCANT");

        servlet.doGet(r.req, r.resp);

        assertEquals(3, utilisateurs().size());
        assertEquals(6, r.attributs.get("nbUtilisateursTotal"));
        assertEquals("COMMERCANT", r.attribut("filtre", FiltreUtilisateursRequete.class).getRole());
    }

    @Test
    void laRechercheParNomOuEmail() throws Exception {
        r.parametre("q", "sara");

        servlet.doGet(r.req, r.resp);

        assertEquals(1, utilisateurs().size());
        assertEquals("sara@antigaspi.ma", utilisateurs().get(0).getEmail());
    }

    @Test
    void leRoleEtLaRecherchePeuventEtreCombines() throws Exception {
        r.parametre("role", "CLIENT").parametre("q", "karim");

        servlet.doGet(r.req, r.resp);

        assertEquals(1, utilisateurs().size());
        assertEquals("karim@antigaspi.ma", utilisateurs().get(0).getEmail());
    }

    @Test
    void unRoleInvalideEstIgnoreAvecUnMessage() throws Exception {
        r.parametre("role", "XYZ");

        servlet.doGet(r.req, r.resp);

        assertEquals(6, utilisateurs().size());
        assertEquals("Rôle invalide", r.attributs.get("flashErreur"));
    }
}
