package com.antigaspi.service.recherche;

import com.antigaspi.model.Role;
import com.antigaspi.model.Utilisateur;

import java.util.List;

/**
 * Critères de recherche des utilisateurs (administration). Tous facultatifs.
 *  - role : rôle exact
 *  - q : mots recherchés dans le prénom, le nom et l'email
 */
public class FiltreUtilisateurs {

    private final Role role;
    private final String q;

    public FiltreUtilisateurs(Role role, String q) {
        this.role = role;
        this.q = q == null || q.isBlank() ? null : q.trim();
    }

    public static FiltreUtilisateurs aucun() {
        return new FiltreUtilisateurs(null, null);
    }

    public Role getRole() {
        return role;
    }

    public String getQ() {
        return q;
    }

    public boolean estActif() {
        return role != null || q != null;
    }

    public List<Utilisateur> appliquer(List<Utilisateur> utilisateurs) {
        return utilisateurs.stream().filter(this::correspond).toList();
    }

    private boolean correspond(Utilisateur u) {
        if (role != null && u.getRole() != role) {
            return false;
        }
        return q == null
                || TexteUtil.contientTousLesMots(u.getPrenom() + " " + u.getNom() + " " + u.getEmail(), q);
    }
}
