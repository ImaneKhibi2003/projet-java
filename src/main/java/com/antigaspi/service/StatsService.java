package com.antigaspi.service;

import com.antigaspi.service.dto.ImpactStats;
import com.antigaspi.service.dto.StatsAdmin;
import com.antigaspi.service.dto.StatsCommercant;
import com.antigaspi.service.dto.StatsDetail;

public interface StatsService {

    /** Lève BusinessException si l'utilisateur n'a pas de commerce. */
    StatsCommercant statsCommercant(Long commercantId);

    StatsAdmin statsAdmin();

    // ---- Étape 5 ----

    /** Graphiques du commerce du commerçant. Lève BusinessException si l'utilisateur n'a pas de commerce. */
    StatsDetail statsDetailCommercant(Long commercantId);

    /** Graphiques de toute la plateforme. */
    StatsDetail statsDetailAdmin();

    /** Impact des paniers retirés par ce client (zéro partout s'il n'en a retiré aucun). */
    ImpactStats impactClient(Long clientId);
}
