package com.antigaspi.web.reservation;

import com.antigaspi.dao.JpaUtil;
import com.antigaspi.model.Evaluation;
import com.antigaspi.model.Role;
import com.antigaspi.web.RequeteSimulee;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.verify;

class MesReservationsServletTest {

    private final MesReservationsServlet servlet = new MesReservationsServlet();

    @BeforeEach
    void preparer() {
        JpaUtil.reinitialiserBase();
    }

    @SuppressWarnings("unchecked")
    @Test
    void laPageRecoitLesAvisDejaDonnesParReservation() throws Exception {
        RequeteSimulee sara = new RequeteSimulee().connecte(5L, Role.CLIENT);

        servlet.doGet(sara.req, sara.resp);

        verify(sara.dispatcher).forward(sara.req, sara.resp);
        Map<Long, Evaluation> evaluations = (Map<Long, Evaluation>) sara.attributs.get("evaluations");
        assertEquals(1, evaluations.size());
        assertEquals(5, evaluations.get(2L).getNote()); // la réservation 2 est déjà évaluée
        assertNull(evaluations.get(1L));
    }

    @SuppressWarnings("unchecked")
    @Test
    void unClientSansAvisRecoitUneTableVide() throws Exception {
        RequeteSimulee karim = new RequeteSimulee().connecte(6L, Role.CLIENT);

        servlet.doGet(karim.req, karim.resp);

        assertTrue(((Map<Long, Evaluation>) karim.attributs.get("evaluations")).isEmpty());
    }
}
