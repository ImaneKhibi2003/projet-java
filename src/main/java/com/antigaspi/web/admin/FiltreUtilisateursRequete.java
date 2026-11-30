package com.antigaspi.web.admin;

import com.antigaspi.model.Role;
import com.antigaspi.service.recherche.FiltreUtilisateurs;
import jakarta.servlet.http.HttpServletRequest;

import java.util.ArrayList;
import java.util.List;

/**
 * Filtre des utilisateurs lu dans les paramètres d'une requête : q et role.
 * Réutilisé par le tableau de bord admin et par l'export CSV.
 * Un rôle invalide est ignoré et produit un message (getErreurs).
 */
public class FiltreUtilisateursRequete {

    private final String role;
    private final String q;
    private final FiltreUtilisateurs filtre;
    private final List<String> erreurs;

    private FiltreUtilisateursRequete(String role, String q, FiltreUtilisateurs filtre, List<String> erreurs) {
        this.role = role;
        this.q = q;
        this.filtre = filtre;
        this.erreurs = erreurs;
    }

    public static FiltreUtilisateursRequete lire(HttpServletRequest req) {
        List<String> erreurs = new ArrayList<>();

        String roleTexte = texte(req.getParameter("role"));
        Role role = null;
        if (!roleTexte.isEmpty()) {
            try {
                role = Role.valueOf(roleTexte);
            } catch (IllegalArgumentException e) {
                erreurs.add("Rôle invalide");
                roleTexte = "";
            }
        }
        String q = texte(req.getParameter("q"));
        return new FiltreUtilisateursRequete(roleTexte, q, new FiltreUtilisateurs(role, q), erreurs);
    }

    private static String texte(String valeur) {
        return valeur == null ? "" : valeur.trim();
    }

    public String getRole() {
        return role;
    }

    public String getQ() {
        return q;
    }

    public FiltreUtilisateurs getFiltre() {
        return filtre;
    }

    public boolean isActif() {
        return filtre.estActif();
    }

    public List<String> getErreurs() {
        return erreurs;
    }
}
