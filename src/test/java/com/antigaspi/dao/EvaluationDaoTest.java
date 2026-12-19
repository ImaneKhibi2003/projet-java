package com.antigaspi.dao;

import com.antigaspi.dao.impl.EvaluationDaoImpl;
import com.antigaspi.model.Evaluation;
import com.antigaspi.model.Reservation;
import jakarta.persistence.PersistenceException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/** Jeu de données : un seul avis, celui de Sara (5) sur la réservation 2 (commerce 1), note 5. */
class EvaluationDaoTest extends AbstractDaoTest {

    private EvaluationDao evaluationDao;

    @BeforeEach
    void preparerEvaluationDao() {
        evaluationDao = new EvaluationDaoImpl();
    }

    private Evaluation nouvelAvis(long reservationId, int note, String commentaire) {
        Reservation r = reservationDao.findById(reservationId).orElseThrow();
        Evaluation e = new Evaluation();
        e.setReservation(r);
        e.setNote(note);
        e.setCommentaire(commentaire);
        return e;
    }

    @Test
    void findByReservationTrouveLAvisDeSara() {
        Evaluation e = evaluationDao.findByReservation(2L).orElseThrow();

        assertEquals(5, e.getNote());
        // Les objets liés sont chargés (lisibles hors transaction)
        assertEquals("Boulangerie Al Baraka", e.getReservation().getPanier().getCommerce().getNom());
        assertEquals("sara@antigaspi.ma", e.getReservation().getUtilisateur().getEmail());
    }

    @Test
    void findByReservationSansAvisEstVide() {
        assertTrue(evaluationDao.findByReservation(3L).isEmpty());
    }

    @Test
    void findByCommerceNeRetourneQueLesAvisDeCeCommerce() {
        assertEquals(1, evaluationDao.findByCommerce(1L).size());
        assertTrue(evaluationDao.findByCommerce(2L).isEmpty());
    }

    @Test
    void findByUtilisateurRetourneLesAvisDuClient() {
        assertEquals(1, evaluationDao.findByUtilisateur(5L).size());
        assertTrue(evaluationDao.findByUtilisateur(6L).isEmpty());
    }

    @Test
    void laMoyenneEtLeNombreDAvis() {
        assertEquals(5.0, evaluationDao.averageNoteByCommerce(1L), 0.0001);
        assertNull(evaluationDao.averageNoteByCommerce(2L));
        assertEquals(1, evaluationDao.countByCommerce(1L));
        assertEquals(0, evaluationDao.countByCommerce(2L));
    }

    @Test
    void saveCreeUnAvisAvecUneDateAutomatique() {
        Evaluation cree = evaluationDao.save(nouvelAvis(3L, 4, "Bon repas"));

        assertNotNull(cree.getId());
        Evaluation relu = evaluationDao.findById(cree.getId()).orElseThrow();
        assertNotNull(relu.getDateEvaluation());
        assertEquals(4, relu.getNote());
        assertEquals(4.0, evaluationDao.averageNoteByCommerce(2L), 0.0001);
    }

    @Test
    void findByCommerceClasseLesPlusRecentsDAbord() {
        // Deux avis sur le commerce 1 : celui de Sara (date fixe en novembre) et un nouveau, daté de maintenant
        evaluationDao.save(nouvelAvis(1L, 2, null));

        List<Evaluation> avis = evaluationDao.findByCommerce(1L);

        assertEquals(2, avis.size());
        assertEquals(2, avis.get(0).getNote(), "le plus récent vient en premier");
        assertEquals(5, avis.get(1).getNote());
    }

    @Test
    void uneDeuxiemeEvaluationSurLaMemeReservationEstRefusee() {
        assertThrows(PersistenceException.class, () -> evaluationDao.save(nouvelAvis(2L, 1, "doublon")));
    }
}
