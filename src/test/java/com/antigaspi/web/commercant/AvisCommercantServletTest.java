package com.antigaspi.web.commercant;

import com.antigaspi.dao.JpaUtil;
import com.antigaspi.model.Commerce;
import com.antigaspi.model.Evaluation;
import com.antigaspi.model.Role;
import com.antigaspi.service.dto.NoteCommerce;
import com.antigaspi.web.RequeteSimulee;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.verify;

class AvisCommercantServletTest {

    private final AvisCommercantServlet servlet = new AvisCommercantServlet();

    @BeforeEach
    void preparer() {
        JpaUtil.reinitialiserBase();
    }

    @SuppressWarnings("unchecked")
    @Test
    void laBoulangerieVoitLAvisDeSara() throws Exception {
        RequeteSimulee r = new RequeteSimulee().connecte(2L, Role.COMMERCANT);

        servlet.doGet(r.req, r.resp);

        verify(r.req).getRequestDispatcher("/WEB-INF/views/commercant/avis.jsp");
        verify(r.dispatcher).forward(r.req, r.resp);
        assertEquals("Boulangerie Al Baraka", r.attribut("commerce", Commerce.class).getNom());
        NoteCommerce note = r.attribut("noteCommerce", NoteCommerce.class);
        assertEquals(5.0, note.getMoyenne(), 0.0001);
        assertEquals(1, note.getNombreAvis());
        List<Evaluation> avis = (List<Evaluation>) r.attributs.get("avis");
        assertEquals(1, avis.size());
        assertEquals("Sara", avis.get(0).getReservation().getUtilisateur().getPrenom());
    }

    @SuppressWarnings("unchecked")
    @Test
    void unCommerceSansAvisNePlantePas() throws Exception {
        RequeteSimulee r = new RequeteSimulee().connecte(4L, Role.COMMERCANT); // primeur

        servlet.doGet(r.req, r.resp);

        assertNull(r.attribut("noteCommerce", NoteCommerce.class).getMoyenne());
        assertTrue(((List<Evaluation>) r.attributs.get("avis")).isEmpty());
        verify(r.dispatcher).forward(r.req, r.resp);
    }

    @Test
    void unCompteSansCommerceVoitSeulementUnMessage() throws Exception {
        RequeteSimulee r = new RequeteSimulee().connecte(1L, Role.COMMERCANT);

        servlet.doGet(r.req, r.resp);

        assertEquals("Aucun commerce n'est associé à votre compte", r.attributs.get("flashErreur"));
        assertNull(r.attributs.get("avis"));
        verify(r.dispatcher).forward(r.req, r.resp);
    }

    @Test
    void unVisiteurNonConnecteEstRenvoyeVersLaConnexion() throws Exception {
        RequeteSimulee anonyme = new RequeteSimulee();

        servlet.doGet(anonyme.req, anonyme.resp);

        verify(anonyme.resp).sendRedirect("/antigaspi/login");
    }
}
