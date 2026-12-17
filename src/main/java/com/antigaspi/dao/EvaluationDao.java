package com.antigaspi.dao;

import com.antigaspi.model.Evaluation;

import java.util.List;
import java.util.Optional;

public interface EvaluationDao extends CrudDao<Evaluation, Long> {
    Optional<Evaluation> findByReservation(Long reservationId);
    List<Evaluation> findByCommerce(Long commerceId);        // plus récentes d'abord
    List<Evaluation> findByUtilisateur(Long utilisateurId);  // avis déjà donnés par un client
    Double averageNoteByCommerce(Long commerceId);           // null s'il n'y a aucun avis
    long countByCommerce(Long commerceId);
}
