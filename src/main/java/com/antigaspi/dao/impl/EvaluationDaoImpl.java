package com.antigaspi.dao.impl;

import com.antigaspi.dao.EvaluationDao;
import com.antigaspi.model.Evaluation;

import java.util.List;
import java.util.Optional;

public class EvaluationDaoImpl extends AbstractJpaDao<Evaluation> implements EvaluationDao {

    // Jointures partagées : réservation, panier, commerce et client (évite les LazyInitializationException dans les JSP)
    private static final String FETCH =
            "join fetch e.reservation r join fetch r.panier p join fetch p.commerce join fetch r.utilisateur";

    public EvaluationDaoImpl() {
        super(Evaluation.class, FETCH);
    }

    @Override
    public Optional<Evaluation> findByReservation(Long reservationId) {
        return lire(em -> em.createQuery(
                        "select e from Evaluation e " + FETCH + " where r.id = :id", Evaluation.class)
                .setParameter("id", reservationId)
                .getResultStream()
                .findFirst());
    }

    @Override
    public List<Evaluation> findByCommerce(Long commerceId) {
        return lire(em -> em.createQuery(
                        "select e from Evaluation e " + FETCH
                        + " where p.commerce.id = :id order by e.dateEvaluation desc, e.id desc", Evaluation.class)
                .setParameter("id", commerceId)
                .getResultList());
    }

    @Override
    public List<Evaluation> findByUtilisateur(Long utilisateurId) {
        return lire(em -> em.createQuery(
                        "select e from Evaluation e " + FETCH
                        + " where r.utilisateur.id = :id order by e.dateEvaluation desc, e.id desc", Evaluation.class)
                .setParameter("id", utilisateurId)
                .getResultList());
    }

    @Override
    public Double averageNoteByCommerce(Long commerceId) {
        return lire(em -> em.createQuery(
                        "select avg(e.note) from Evaluation e where e.reservation.panier.commerce.id = :id", Double.class)
                .setParameter("id", commerceId)
                .getSingleResult()); // null s'il n'y a aucune ligne
    }

    @Override
    public long countByCommerce(Long commerceId) {
        return lire(em -> em.createQuery(
                        "select count(e) from Evaluation e where e.reservation.panier.commerce.id = :id", Long.class)
                .setParameter("id", commerceId)
                .getSingleResult());
    }
}
