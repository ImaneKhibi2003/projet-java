package com.antigaspi.web.commercant;

import com.antigaspi.dao.JpaUtil;
import com.antigaspi.model.Commerce;
import com.antigaspi.model.Reservation;
import com.antigaspi.model.Role;
import com.antigaspi.web.RequeteSimulee;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.verify;

/** Commerçant 2 = boulangerie : 2 paniers, 2 réservations (A1B2C3 RESERVEE, D4E5F6 RETIREE, toutes deux de Sara). */
class CommercantDashboardServletTest {

    private final CommercantDashboardServlet servlet = new CommercantDashboardServlet();
    private RequeteSimulee r;

    @BeforeEach
    void preparer() {
        JpaUtil.reinitialiserBase();
        r = new RequeteSimulee().connecte(2L, Role.COMMERCANT);
    }

    @SuppressWarnings("unchecked")
    private List<Reservation> reservations() {
        return (List<Reservation>) r.attributs.get("reservations");
    }

    @Test
    void sansFiltreAfficheToutesLesReservations() throws Exception {
        servlet.doGet(r.req, r.resp);

        verify(r.req).getRequestDispatcher("/WEB-INF/views/commercant/dashboard.jsp");
        verify(r.dispatcher).forward(r.req, r.resp);
        assertEquals("Boulangerie Al Baraka", r.attribut("commerce", Commerce.class).getNom());
        assertNotNull(r.attributs.get("stats"));
        assertEquals(2, ((List<?>) r.attributs.get("paniers")).size());
        assertEquals(2, reservations().size());
        assertEquals(2, r.attributs.get("nbReservationsTotal"));
        assertFalse(r.attribut("filtre", FiltreReservationsRequete.class).isActif());
    }

    @Test
    void leFiltreParStatutReduitLaListeMaisPasLeTotal() throws Exception {
        r.parametre("statut", "RETIREE");

        servlet.doGet(r.req, r.resp);

        assertEquals(1, reservations().size());
        assertEquals("D4E5F6", reservations().get(0).getCodeRetrait());
        assertEquals(2, r.attributs.get("nbReservationsTotal"));
        FiltreReservationsRequete filtre = r.attribut("filtre", FiltreReservationsRequete.class);
        assertTrue(filtre.isActif());
        assertEquals("RETIREE", filtre.getStatut()); // pour réafficher le formulaire
    }

    @Test
    void leFiltreParRechercheTextuelle() throws Exception {
        r.parametre("q", "a1b2");

        servlet.doGet(r.req, r.resp);

        assertEquals(1, reservations().size());
        assertEquals("A1B2C3", reservations().get(0).getCodeRetrait());
    }

    @Test
    void unFiltreInvalideEstIgnoreAvecUnMessage() throws Exception {
        r.parametre("du", "abc");

        servlet.doGet(r.req, r.resp);

        assertEquals(2, reservations().size());
        assertEquals("Date invalide (format aaaa-mm-jj)", r.attributs.get("flashErreur"));
    }

    @Test
    void unCompteSansCommerceVoitSeulementUnMessage() throws Exception {
        RequeteSimulee sansCommerce = new RequeteSimulee().connecte(1L, Role.COMMERCANT); // l'admin n'a pas de commerce

        servlet.doGet(sansCommerce.req, sansCommerce.resp);

        assertEquals("Aucun commerce n'est associé à votre compte", sansCommerce.attributs.get("flashErreur"));
        assertNull(sansCommerce.attributs.get("reservations"));
        verify(sansCommerce.dispatcher).forward(sansCommerce.req, sansCommerce.resp);
    }

    @Test
    void unVisiteurNonConnecteEstRenvoyeVersLaConnexion() throws Exception {
        RequeteSimulee anonyme = new RequeteSimulee();

        servlet.doGet(anonyme.req, anonyme.resp);

        verify(anonyme.resp).sendRedirect("/antigaspi/login");
    }
}
