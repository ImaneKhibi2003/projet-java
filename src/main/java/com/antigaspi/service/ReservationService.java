package com.antigaspi.service;

import com.antigaspi.model.Reservation;

import java.util.List;

public interface ReservationService {

    /**
     * Réserve des paniers pour un client. Transaction avec verrou sur le panier :
     * vérifie statut, date, quantité, anti-doublon, décrémente le stock, passe le panier
     * à EPUISE s'il ne reste rien et génère le code de retrait.
     */
    Reservation reserver(Long clientId, Long panierId, int quantite);

    /** Annule une réservation RESERVEE du client, rend les paniers au stock. */
    void annuler(Long clientId, Long reservationId);

    /**
     * Expiration (B3.5), appelée toutes les 15 minutes par ExpirationJob.
     * Dans une seule transaction :
     * 1. toute réservation RESERVEE dont la fenêtre de retrait est dépassée passe à EXPIREE
     *    et rend son stock au panier ;
     * 2. tout panier DISPONIBLE ou EPUISE dont la date de fin est dépassée passe à EXPIRE.
     * Une réservation déjà traitée n'est jamais retraitée (elle n'est plus RESERVEE).
     *
     * @return le nombre de réservations passées à EXPIREE
     */
    int expirerReservations();

    List<Reservation> listerParClient(Long clientId);

    List<Reservation> listerParCommerce(Long commerceId);
}
