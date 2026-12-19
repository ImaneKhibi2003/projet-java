package com.antigaspi.web.panier;

import com.antigaspi.dao.JpaUtil;
import com.antigaspi.service.dto.NoteCommerce;
import com.antigaspi.web.RequeteSimulee;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.verify;

class PanierDetailServletTest {

    private final PanierDetailServlet servlet = new PanierDetailServlet();

    @BeforeEach
    void preparer() {
        JpaUtil.reinitialiserBase();
    }

    @Test
    void leDetailAfficheLaNoteDuCommerce() throws Exception {
        RequeteSimulee r = new RequeteSimulee().parametre("id", "1"); // panier de la boulangerie

        servlet.doGet(r.req, r.resp);

        verify(r.dispatcher).forward(r.req, r.resp);
        NoteCommerce note = r.attribut("noteCommerce", NoteCommerce.class);
        assertEquals(5.0, note.getMoyenne(), 0.0001);
        assertEquals(1, note.getNombreAvis());
    }

    @Test
    void unCommerceSansAvisAfficheUneNoteVide() throws Exception {
        RequeteSimulee r = new RequeteSimulee().parametre("id", "3"); // restaurant

        servlet.doGet(r.req, r.resp);

        assertNull(r.attribut("noteCommerce", NoteCommerce.class).getMoyenne());
        assertEquals(0, r.attribut("noteCommerce", NoteCommerce.class).getNombreAvis());
    }
}
