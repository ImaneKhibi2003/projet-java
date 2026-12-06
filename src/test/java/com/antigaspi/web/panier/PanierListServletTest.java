package com.antigaspi.web.panier;

import com.antigaspi.dao.JpaUtil;
import com.antigaspi.model.Panier;
import com.antigaspi.web.RequeteSimulee;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.verify;

/**
 * Données de démo : 5 paniers disponibles (tous à Casablanca), dont le 1 « Panier viennoiseries » (20 DH),
 * le 2 « Panier pâtisseries », le 4 « Panier surprise dîner » (Restaurant). Suppose une date avant le 31/12/2026.
 */
class PanierListServletTest {

    private final PanierListServlet servlet = new PanierListServlet();
    private RequeteSimulee r;

    @BeforeEach
    void preparer() {
        JpaUtil.reinitialiserBase();
        r = new RequeteSimulee();
    }

    @SuppressWarnings("unchecked")
    private List<Panier> paniers() {
        return (List<Panier>) r.attributs.get("paniers");
    }

    @Test
    void sansParametreAfficheTousLesPaniersDisponibles() throws Exception {
        servlet.doGet(r.req, r.resp);

        verify(r.req).getRequestDispatcher("/WEB-INF/views/panier/list.jsp");
        verify(r.dispatcher).forward(r.req, r.resp);
        assertEquals(5, paniers().size());
        assertEquals(5, r.attributs.get("total"));
        assertEquals(1, r.attributs.get("page"));
        assertEquals(1, r.attributs.get("nbPages"));
        assertEquals("date", r.attributs.get("tri"));
        assertEquals("tri=date", r.attributs.get("filtres"));
        assertEquals(List.of("Casablanca"), r.attributs.get("villes"));
        assertTrue(((List<?>) r.attributs.get("categories")).size() >= 3);
    }

    @Test
    void laRechercheParMotCleFiltreEtEstConserveePourLaPagination() throws Exception {
        r.parametre("q", "  croissant ");

        servlet.doGet(r.req, r.resp);

        assertEquals(1, paniers().size());
        assertEquals(1L, paniers().get(0).getId());
        assertEquals("croissant", r.attributs.get("q"));
        assertEquals("tri=date&q=croissant", r.attributs.get("filtres"));
    }

    @Test
    void laRechercheIgnoreLesAccents() throws Exception {
        r.parametre("q", "patisserie");

        servlet.doGet(r.req, r.resp);

        assertEquals(1, paniers().size());
        assertEquals(2L, paniers().get(0).getId());
    }

    @Test
    void uneVilleSansCommerceDonneUneListeVide() throws Exception {
        r.parametre("ville", "Rabat");

        servlet.doGet(r.req, r.resp);

        assertTrue(paniers().isEmpty());
        assertEquals(0, r.attributs.get("total"));
        assertEquals(1, r.attributs.get("nbPages")); // au moins une page, même vide
    }

    @Test
    void lesFiltresSeCombinentEtSontTousConservesDansLesLiens() throws Exception {
        r.parametre("categorie", "Restaurant").parametre("q", "surprise").parametre("ville", "casablanca");

        servlet.doGet(r.req, r.resp);

        assertEquals(1, paniers().size());
        assertEquals(4L, paniers().get(0).getId());
        assertEquals("tri=date&categorie=Restaurant&ville=casablanca&q=surprise", r.attributs.get("filtres"));
    }

    @Test
    void unPrixMaximumInvalideEstIgnoreAvecUnMessage() throws Exception {
        r.parametre("prixMax", "abc");

        servlet.doGet(r.req, r.resp);

        assertEquals("Le prix maximum doit être un nombre positif", r.attributs.get("flashErreur"));
        assertEquals(5, paniers().size());
        assertNull(r.attributs.get("prixMaxSaisi"));
    }

    @Test
    void leTriParPrixMetLeMoinsCherEnPremier() throws Exception {
        r.parametre("tri", "prix");

        servlet.doGet(r.req, r.resp);

        assertEquals("prix", r.attributs.get("tri"));
        assertEquals(1L, paniers().get(0).getId());
    }

    @Test
    void unNumeroDePageHorsLimitesEstRamene() throws Exception {
        r.parametre("page", "99");

        servlet.doGet(r.req, r.resp);

        assertEquals(1, r.attributs.get("page"));
        assertEquals(5, paniers().size());
    }
}
