package com.antigaspi.web.admin;

import com.antigaspi.dao.JpaUtil;
import com.antigaspi.service.dto.StatsAdmin;
import com.antigaspi.service.dto.StatsDetail;
import com.antigaspi.web.RequeteSimulee;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.verify;

class StatistiquesAdminServletTest {

    @BeforeEach
    void preparer() {
        JpaUtil.reinitialiserBase();
    }

    @Test
    void laPageRecoitLesStatistiquesGlobalesEtLeDetail() throws Exception {
        RequeteSimulee r = new RequeteSimulee();

        new StatistiquesAdminServlet().doGet(r.req, r.resp);

        verify(r.req).getRequestDispatcher("/WEB-INF/views/admin/statistiques.jsp");
        verify(r.dispatcher).forward(r.req, r.resp);
        assertEquals(6, r.attribut("stats", StatsAdmin.class).getNbUtilisateurs());
        StatsDetail detail = r.attribut("statsDetail", StatsDetail.class);
        assertEquals(14, detail.getJours().size());
        assertEquals(3, detail.getImpact().getRepasSauves());
        assertNotNull(r.attributs.get("hypotheseKg"));
        assertNotNull(r.attributs.get("hypotheseCo2"));
    }
}
