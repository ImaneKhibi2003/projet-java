package com.antigaspi.service.dto;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Données des graphiques de statistiques.
 * jours et reservationsParJour sont deux listes parallèles : jours.get(i) <-> reservationsParJour.get(i).
 */
public class StatsDetail {

    private final List<String> jours;
    private final List<Integer> reservationsParJour;
    private final Map<String, Integer> repartitionStatuts;
    private final List<LigneTopPanier> topPaniers;
    private final ImpactStats impact;

    public StatsDetail(List<String> jours, List<Integer> reservationsParJour,
                       Map<String, Integer> repartitionStatuts, List<LigneTopPanier> topPaniers,
                       ImpactStats impact) {
        this.jours = List.copyOf(jours);
        this.reservationsParJour = List.copyOf(reservationsParJour);
        this.repartitionStatuts = new LinkedHashMap<>(repartitionStatuts); // garde l'ordre
        this.topPaniers = List.copyOf(topPaniers);
        this.impact = impact;
    }

    /** Les 14 derniers jours, du plus ancien au plus récent, au format "dd/MM". */
    public List<String> getJours() {
        return new ArrayList<>(jours);
    }

    /** Nombre de réservations créées chaque jour (tous statuts), même ordre que getJours(). */
    public List<Integer> getReservationsParJour() {
        return new ArrayList<>(reservationsParJour);
    }

    /** Nombre de réservations par statut, clés dans cet ordre : RESERVEE, RETIREE, ANNULEE, EXPIREE. */
    public Map<String, Integer> getRepartitionStatuts() {
        return new LinkedHashMap<>(repartitionStatuts);
    }

    /** Les 5 paniers les plus retirés (quantité décroissante). */
    public List<LigneTopPanier> getTopPaniers() {
        return new ArrayList<>(topPaniers);
    }

    public ImpactStats getImpact() {
        return impact;
    }
}
