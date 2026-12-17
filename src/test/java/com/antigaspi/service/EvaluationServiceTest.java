package com.antigaspi.service;

import com.antigaspi.dao.EvaluationDao;
import com.antigaspi.dao.JpaUtil;
import com.antigaspi.dao.ReservationDao;
import com.antigaspi.dao.impl.EvaluationDaoImpl;
import com.antigaspi.dao.impl.ReservationDaoImpl;
import com.antigaspi.exception.BusinessException;
import com.antigaspi.model.Evaluation;
import com.antigaspi.service.dto.NoteCommerce;
import com.antigaspi.service.impl.EvaluationServiceImpl;
import jakarta.persistence.PersistenceException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * Données de démonstration : Sara (5) a retiré la réservation 2 (commerce 1) et l'a déjà évaluée (note 5) ;
 * Karim (6) a retiré la réservation 3 (commerce 2) sans avis ; la réservation 1 est en cours, la 4 annulée.
 */
class EvaluationServiceTest {

    private EvaluationService service;
    private EvaluationDao evaluationDao;

    @BeforeEach
    void preparer() {
        JpaUtil.reinitialiserBase();
        service = new EvaluationServiceImpl();
        evaluationDao = new EvaluationDaoImpl();
    }

    private String erreur(Long client, Long reservation, int note, String commentaire) {
        return assertThrows(BusinessException.class,
                () -> service.evaluer(client, reservation, note, commentaire)).getMessage();
    }

    @Test
    void unClientEvalueSaReservationRetiree() {
        Evaluation e = service.evaluer(6L, 3L, 4, "Très bon repas");

        assertNotNull(e.getId());
        assertEquals(4, evaluationDao.findByReservation(3L).orElseThrow().getNote());
        assertEquals(4.0, service.noteCommerce(2L).getMoyenne(), 0.0001);
        assertEquals(1, service.noteCommerce(2L).getNombreAvis());
    }

    @Test
    void uneReservationDejaEvalueeEstRefusee() {
        assertEquals("Vous avez déjà évalué cette réservation", erreur(5L, 2L, 3, null));
        assertEquals(1, service.listerParCommerce(1L).size());
    }

    @Test
    void onNeNotePasLaReservationDUnAutreClient() {
        assertEquals("Cette réservation ne vous appartient pas", erreur(6L, 2L, 3, null));
    }

    @Test
    void seuleUneReservationRetireePeutEtreEvaluee() {
        assertEquals("Seule une réservation retirée peut être évaluée", erreur(5L, 1L, 4, null)); // en cours
        assertEquals("Seule une réservation retirée peut être évaluée", erreur(6L, 4L, 4, null)); // annulée
    }

    @Test
    void laNoteDoitEtreCompriseEntre1Et5() {
        assertEquals("La note doit être comprise entre 1 et 5", erreur(6L, 3L, 0, null));
        assertEquals("La note doit être comprise entre 1 et 5", erreur(6L, 3L, 6, null));
        assertTrue(evaluationDao.findByReservation(3L).isEmpty(), "rien n'est enregistré");
    }

    @Test
    void unCommentaireDe500CaracteresEstAccepteUnPlusLongRefuse() {
        assertEquals("Le commentaire ne peut pas dépasser 500 caractères", erreur(6L, 3L, 4, "x".repeat(501)));

        service.evaluer(6L, 3L, 4, "x".repeat(500));
        assertEquals(500, evaluationDao.findByReservation(3L).orElseThrow().getCommentaire().length());
    }

    @Test
    void unCommentaireVideDevientNull() {
        service.evaluer(6L, 3L, 5, "   ");
        assertNull(evaluationDao.findByReservation(3L).orElseThrow().getCommentaire());
    }

    @Test
    void leCommentaireEstNettoyeParTrim() {
        service.evaluer(6L, 3L, 5, "  merci  ");
        assertEquals("merci", evaluationDao.findByReservation(3L).orElseThrow().getCommentaire());
    }

    @Test
    void uneReservationInconnueOuAbsenteEstRefusee() {
        assertEquals("Réservation introuvable", erreur(5L, 9999L, 3, null));
        assertEquals("Réservation introuvable", erreur(5L, null, 3, null));
    }

    @Test
    void noteCommerceAvecEtSansAvis() {
        NoteCommerce avecAvis = service.noteCommerce(1L);
        assertEquals(5.0, avecAvis.getMoyenne(), 0.0001);
        assertEquals(1, avecAvis.getNombreAvis());
        assertEquals(5, avecAvis.getEtoilesPleines());

        NoteCommerce sansAvis = service.noteCommerce(2L);
        assertNull(sansAvis.getMoyenne());
        assertEquals(0, sansAvis.getNombreAvis());
        assertEquals(0, sansAvis.getEtoilesPleines());
    }

    @Test
    void lesListesParCommerceEtParClient() {
        assertEquals(1, service.listerParClient(5L).size());
        assertTrue(service.listerParClient(6L).isEmpty());
        service.evaluer(6L, 3L, 4, null);
        assertEquals(1, service.listerParClient(6L).size());
        assertEquals(1, service.listerParCommerce(2L).size());
    }

    @Test
    void deuxClicsSimultanesNeCreentQuUnSeulAvis() {
        // Simulation : la base refuse le second insert (contrainte UNIQUE) alors que l'avis existe maintenant
        EvaluationDao faux = mock(EvaluationDao.class);
        ReservationDao reservations = new ReservationDaoImpl();
        when(faux.findByReservation(3L)).thenReturn(Optional.empty(), Optional.of(new Evaluation()));
        when(faux.save(any(Evaluation.class))).thenThrow(new PersistenceException("contrainte UNIQUE"));
        EvaluationService concurrent = new EvaluationServiceImpl(faux, reservations);

        BusinessException e = assertThrows(BusinessException.class, () -> concurrent.evaluer(6L, 3L, 4, null));

        assertEquals("Vous avez déjà évalué cette réservation", e.getMessage());
    }
}
