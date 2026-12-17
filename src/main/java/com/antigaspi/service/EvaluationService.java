package com.antigaspi.service;

import com.antigaspi.model.Evaluation;
import com.antigaspi.service.dto.NoteCommerce;

import java.util.List;

public interface EvaluationService {
    /** Le client note le commerce d'une réservation retirée (une seule évaluation par réservation). */
    Evaluation evaluer(Long clientId, Long reservationId, int note, String commentaire);

    List<Evaluation> listerParCommerce(Long commerceId);   // plus récentes d'abord

    List<Evaluation> listerParClient(Long clientId);       // avis déjà donnés par ce client

    NoteCommerce noteCommerce(Long commerceId);
}
