package com.antigaspi.web.reservation;

import com.antigaspi.dao.JpaUtil;
import com.antigaspi.model.Role;
import com.antigaspi.service.dto.ImpactStats;
import com.antigaspi.web.RequeteSimulee;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.verify;

/** Karim (6) a retiré 2 paniers (réservation 3) ; Sara (5) en a retiré 1 ; l'admin (1) aucun. */
class ImpactClientServletTest {

    private final ImpactClientServlet servlet = new ImpactClientServlet();

    @BeforeEach
    void preparer() {
        JpaUtil.reinitialiserBase();
    }

    @Test
    void lePageAfficheLImpactDuClientConnecte() throws Exception {
        RequeteSimulee karim = new RequeteSimulee().connecte(6L, Role.CLIENT);

        servlet.doGet(karim.req, karim.resp);

        verify(karim.req).getRequestDispatcher("/WEB-INF/views/reservation/impact.jsp");
        verify(karim.dispatcher).forward(karim.req, karim.resp);
        ImpactStats impact = karim.attribut("impact", ImpactStats.class);
        assertEquals(2, impact.getRepasSauves());
        assertEquals(4.0, impact.getKgSauves(), 0.0001);

        RequeteSimulee sara = new RequeteSimulee().connecte(5L, Role.CLIENT);
        servlet.doGet(sara.req, sara.resp);
        assertEquals(1, sara.attribut("impact", ImpactStats.class).getRepasSauves());
    }

    @Test
    void unClientSansRetraitVoitDesZeros() throws Exception {
        RequeteSimulee sansRetrait = new RequeteSimulee().connecte(1L, Role.CLIENT);

        servlet.doGet(sansRetrait.req, sansRetrait.resp);

        assertEquals(0, sansRetrait.attribut("impact", ImpactStats.class).getRepasSauves());
        verify(sansRetrait.dispatcher).forward(sansRetrait.req, sansRetrait.resp);
    }

    @Test
    void unVisiteurNonConnecteEstRenvoyeVersLaConnexion() throws Exception {
        RequeteSimulee anonyme = new RequeteSimulee();

        servlet.doGet(anonyme.req, anonyme.resp);

        verify(anonyme.resp).sendRedirect("/antigaspi/login");
    }
}
