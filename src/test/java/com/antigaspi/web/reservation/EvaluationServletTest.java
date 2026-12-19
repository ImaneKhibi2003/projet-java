package com.antigaspi.web.reservation;

import com.antigaspi.dao.JpaUtil;
import com.antigaspi.dao.impl.EvaluationDaoImpl;
import com.antigaspi.model.Role;
import com.antigaspi.web.RequeteSimulee;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.verify;

class EvaluationServletTest {

    private final EvaluationServlet servlet = new EvaluationServlet();

    @BeforeEach
    void preparer() {
        JpaUtil.reinitialiserBase();
    }

    private RequeteSimulee karim(String reservationId, String note, String commentaire) {
        return new RequeteSimulee().connecte(6L, Role.CLIENT)
                .parametre("reservationId", reservationId)
                .parametre("note", note)
                .parametre("commentaire", commentaire);
    }

    @Test
    void unAvisValideEstEnregistreEtLeClientRedirige() throws Exception {
        RequeteSimulee r = karim("3", "4", "Très bien");

        servlet.doPost(r.req, r.resp);

        verify(r.session).setAttribute("flashSucces", "Merci pour votre avis !");
        verify(r.resp).sendRedirect("/antigaspi/client/reservations");
        assertEquals(4, new EvaluationDaoImpl().findByReservation(3L).orElseThrow().getNote());
    }

    @Test
    void uneErreurMetierEstAfficheeEnMessageFlash() throws Exception {
        RequeteSimulee r = karim("2", "4", null); // réservation de Sara, évaluée par Karim

        servlet.doPost(r.req, r.resp);

        verify(r.session).setAttribute("flashErreur", "Cette réservation ne vous appartient pas");
        verify(r.resp).sendRedirect("/antigaspi/client/reservations");
    }

    @Test
    void uneNoteNonNumeriqueEstRefusee() throws Exception {
        RequeteSimulee r = karim("3", "abc", null);

        servlet.doPost(r.req, r.resp);

        verify(r.session).setAttribute("flashErreur", "La note doit être comprise entre 1 et 5");
        assertTrue(new EvaluationDaoImpl().findByReservation(3L).isEmpty());
    }

    @Test
    void uneReservationInvalideEstRefusee() throws Exception {
        RequeteSimulee r = karim(null, "4", null);

        servlet.doPost(r.req, r.resp);

        verify(r.session).setAttribute("flashErreur", "Réservation invalide");
    }

    @Test
    void unVisiteurNonConnecteEstRenvoyeVersLaConnexion() throws Exception {
        RequeteSimulee anonyme = new RequeteSimulee();

        servlet.doPost(anonyme.req, anonyme.resp);

        verify(anonyme.resp).sendRedirect("/antigaspi/login");
    }

    @Test
    void unAccesEnGetRedirigeVersLesReservations() throws Exception {
        RequeteSimulee r = karim("3", "4", null);

        servlet.doGet(r.req, r.resp);

        verify(r.resp).sendRedirect("/antigaspi/client/reservations");
    }
}
