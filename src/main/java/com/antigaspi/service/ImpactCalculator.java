package com.antigaspi.service;

import com.antigaspi.model.Reservation;
import com.antigaspi.model.StatutReservation;
import com.antigaspi.service.dto.ImpactStats;

import java.math.BigDecimal;
import java.util.List;

/**
 * Calcule l'impact des paniers retirés.
 *
 * ATTENTION : les deux constantes ci-dessous sont des HYPOTHÈSES PÉDAGOGIQUES du projet, pas des mesures.
 * À présenter comme telles à la soutenance (et à modifier ici, en un seul endroit, si besoin).
 */
public final class ImpactCalculator {

    /** Hypothèse : un panier sauvé représente environ 2 kg de nourriture. */
    public static final double KG_PAR_PANIER = 2.0;

    /** Hypothèse : 1 kg de nourriture gaspillée correspond à environ 2,5 kg d'équivalent CO2. */
    public static final double CO2_PAR_KG = 2.5;

    private ImpactCalculator() {
    }

    /** Impact des seules réservations RETIREE de la liste. */
    public static ImpactStats calculer(List<Reservation> reservations) {
        int repas = 0;
        BigDecimal economies = BigDecimal.ZERO;
        for (Reservation r : reservations) {
            if (r.getStatut() != StatutReservation.RETIREE) {
                continue;
            }
            repas += r.getQuantite();
            BigDecimal ecartParPanier = r.getPanier().getPrixInitial().subtract(r.getPanier().getPrixReduit());
            economies = economies.add(ecartParPanier.multiply(BigDecimal.valueOf(r.getQuantite())));
        }
        double kg = repas * KG_PAR_PANIER;
        return new ImpactStats(repas, kg, kg * CO2_PAR_KG, economies);
    }
}
