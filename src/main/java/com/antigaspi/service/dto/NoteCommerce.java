package com.antigaspi.service.dto;

/**
 * Note moyenne d'un commerce. Classe avec getters (et non un record) : les JSP de Tomcat 10.1
 * ne savent pas lire les records.
 */
public class NoteCommerce {

    private final Double moyenne;   // null s'il n'y a aucun avis
    private final int nombreAvis;

    public NoteCommerce(Double moyenne, int nombreAvis) {
        this.moyenne = moyenne;
        this.nombreAvis = nombreAvis;
    }

    public Double getMoyenne() {
        return moyenne;
    }

    public int getNombreAvis() {
        return nombreAvis;
    }

    /** Nombre d'étoiles pleines (moyenne arrondie), 0 s'il n'y a aucun avis : pratique pour les JSP. */
    public int getEtoilesPleines() {
        return moyenne == null ? 0 : (int) Math.round(moyenne);
    }
}
