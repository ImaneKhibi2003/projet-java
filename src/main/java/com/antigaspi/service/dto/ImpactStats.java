package com.antigaspi.service.dto;

import java.math.BigDecimal;

/** Impact estimé des paniers retirés (classe à getters : EL 5.0 ne lit pas les records). */
public class ImpactStats {

    private final int repasSauves;
    private final double kgSauves;
    private final double co2EviteKg;
    private final BigDecimal economies;

    public ImpactStats(int repasSauves, double kgSauves, double co2EviteKg, BigDecimal economies) {
        this.repasSauves = repasSauves;
        this.kgSauves = kgSauves;
        this.co2EviteKg = co2EviteKg;
        this.economies = economies;
    }

    /** Nombre de paniers retirés (somme des quantités des réservations RETIREE). */
    public int getRepasSauves() {
        return repasSauves;
    }

    /** Estimation des kilos de nourriture sauvés (voir ImpactCalculator). */
    public double getKgSauves() {
        return kgSauves;
    }

    /** Estimation du CO2 évité, en kg équivalent CO2 (voir ImpactCalculator). */
    public double getCo2EviteKg() {
        return co2EviteKg;
    }

    /** Somme de (prix initial - prix réduit) x quantité des paniers retirés : ce que les clients ont économisé. */
    public BigDecimal getEconomies() {
        return economies;
    }
}
