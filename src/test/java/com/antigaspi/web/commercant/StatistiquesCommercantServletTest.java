package com.antigaspi.web.commercant;

import com.antigaspi.dao.JpaUtil;
import com.antigaspi.model.Commerce;
import com.antigaspi.model.Role;
import com.antigaspi.service.ImpactCalculator;
import com.antigaspi.service.dto.StatsDetail;
import com.antigaspi.web.RequeteSimulee;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.verify;

class StatistiquesCommercantServletTest {

    private final StatistiquesCommercantServlet servlet = new StatistiquesCommercantServlet();

    @BeforeEach
    void preparer() {
        JpaUtil.reinitialiserBase();
    }

    @Test
    void lePageDeStatistiquesRecoitToutesSesDonnees() throws Exception {
        RequeteSimulee r = new RequeteSimulee().connecte(2L, Role.COMMERCANT);

        servlet.doGet(r.req, r.resp);

        verify(r.req).getRequestDispatcher("/WEB-INF/views/commercant/statistiques.jsp");
        verify(r.dispatcher).forward(r.req, r.resp);
        assertEquals("Boulangerie Al Baraka", r.attribut("commerce", Commerce.class).getNom());
        assertNotNull(r.attributs.get("stats"));
        StatsDetail detail = r.attribut("statsDetail", StatsDetail.class);
        assertEquals(14, detail.getJours().size());
        assertEquals(1, detail.getImpact().getRepasSauves());
        assertEquals(ImpactCalculator.KG_PAR_PANIER, r.attributs.get("hypotheseKg"));
        assertEquals(ImpactCalculator.CO2_PAR_KG, r.attributs.get("hypotheseCo2"));
    }

    @Test
    void unCompteSansCommerceVoitSeulementUnMessage() throws Exception {
        RequeteSimulee r = new RequeteSimulee().connecte(1L, Role.COMMERCANT);

        servlet.doGet(r.req, r.resp);

        assertEquals("Aucun commerce n'est associé à votre compte", r.attributs.get("flashErreur"));
        assertNull(r.attributs.get("statsDetail"));
        verify(r.dispatcher).forward(r.req, r.resp);
    }

    @Test
    void unVisiteurNonConnecteEstRenvoyeVersLaConnexion() throws Exception {
        RequeteSimulee r = new RequeteSimulee();

        servlet.doGet(r.req, r.resp);

        verify(r.resp).sendRedirect("/antigaspi/login");
    }
}
