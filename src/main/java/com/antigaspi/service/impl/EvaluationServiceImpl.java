package com.antigaspi.service.impl;

import com.antigaspi.dao.EvaluationDao;
import com.antigaspi.dao.JpaUtil;
import com.antigaspi.dao.ReservationDao;
import com.antigaspi.dao.impl.EvaluationDaoImpl;
import com.antigaspi.dao.impl.ReservationDaoImpl;
import com.antigaspi.exception.BusinessException;
import com.antigaspi.exception.TechnicalException;
import com.antigaspi.model.Evaluation;
import com.antigaspi.model.Reservation;
import com.antigaspi.model.StatutReservation;
import com.antigaspi.service.EvaluationService;
import com.antigaspi.service.dto.NoteCommerce;
import jakarta.persistence.PersistenceException;

import java.util.List;
import java.util.Optional;

/**
 * Avis et notes sur les commerces (B5.1).
 *
 * Règles de evaluer() : la réservation existe, appartient au client, est RETIREE et n'a pas encore
 * d'avis ; la note est comprise entre 1 et 5 ; le commentaire fait 500 caractères au plus.
 */
public class EvaluationServiceImpl implements EvaluationService {

    static final int COMMENTAIRE_MAX = 500;
    private static final String MSG_DEJA_EVALUEE = "Vous avez déjà évalué cette réservation";

    private final EvaluationDao evaluationDao;
    private final ReservationDao reservationDao;

    public EvaluationServiceImpl() {
        this(new EvaluationDaoImpl(), new ReservationDaoImpl());
    }

    public EvaluationServiceImpl(EvaluationDao evaluationDao, ReservationDao reservationDao) {
        this.evaluationDao = evaluationDao;
        this.reservationDao = reservationDao;
    }

    @Override
    public Evaluation evaluer(Long clientId, Long reservationId, int note, String commentaire) {
        try {
            return JpaUtil.inTransaction(() -> {
                Optional<Reservation> trouvee = reservationId == null
                        ? Optional.empty() : reservationDao.findById(reservationId);
                Reservation reservation = trouvee.orElseThrow(() -> new BusinessException("Réservation introuvable"));

                if (clientId == null || !reservation.getUtilisateur().getId().equals(clientId)) {
                    throw new BusinessException("Cette réservation ne vous appartient pas");
                }
                if (reservation.getStatut() != StatutReservation.RETIREE) {
                    throw new BusinessException("Seule une réservation retirée peut être évaluée");
                }
                if (evaluationDao.findByReservation(reservationId).isPresent()) {
                    throw new BusinessException(MSG_DEJA_EVALUEE);
                }
                if (note < 1 || note > 5) {
                    throw new BusinessException("La note doit être comprise entre 1 et 5");
                }
                String texte = commentaire == null ? "" : commentaire.trim();
                if (texte.length() > COMMENTAIRE_MAX) {
                    throw new BusinessException("Le commentaire ne peut pas dépasser " + COMMENTAIRE_MAX + " caractères");
                }

                Evaluation evaluation = new Evaluation();
                evaluation.setReservation(reservation);
                evaluation.setNote(note);
                evaluation.setCommentaire(texte.isEmpty() ? null : texte);
                return evaluationDao.save(evaluation);
            });
        } catch (PersistenceException e) {
            // Deux clics rapides sur « Envoyer » : la contrainte UNIQUE sur evaluation.reservation_id
            // n'en laisse passer qu'un seul. Le second reçoit le message métier.
            if (reservationId != null && evaluationDao.findByReservation(reservationId).isPresent()) {
                throw new BusinessException(MSG_DEJA_EVALUEE);
            }
            throw new TechnicalException("Échec de l'enregistrement de l'avis", e);
        }
    }

    @Override
    public List<Evaluation> listerParCommerce(Long commerceId) {
        return evaluationDao.findByCommerce(commerceId);
    }

    @Override
    public List<Evaluation> listerParClient(Long clientId) {
        return evaluationDao.findByUtilisateur(clientId);
    }

    @Override
    public NoteCommerce noteCommerce(Long commerceId) {
        return new NoteCommerce(evaluationDao.averageNoteByCommerce(commerceId),
                (int) evaluationDao.countByCommerce(commerceId));
    }
}
