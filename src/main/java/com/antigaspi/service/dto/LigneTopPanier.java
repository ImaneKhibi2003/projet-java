package com.antigaspi.service.dto;

import java.math.BigDecimal;

/** Une ligne du classement des paniers les plus retirés. */
public class LigneTopPanier {

    private final String titre;
    private final String commerce;
    private final int quantiteRetiree;
    private final BigDecimal chiffreAffaires;

    public LigneTopPanier(String titre, String commerce, int quantiteRetiree, BigDecimal chiffreAffaires) {
        this.titre = titre;
        this.commerce = commerce;
        this.quantiteRetiree = quantiteRetiree;
        this.chiffreAffaires = chiffreAffaires;
    }

    public String getTitre() {
        return titre;
    }

    public String getCommerce() {
        return commerce;
    }

    public int getQuantiteRetiree() {
        return quantiteRetiree;
    }

    public BigDecimal getChiffreAffaires() {
        return chiffreAffaires;
    }
}
