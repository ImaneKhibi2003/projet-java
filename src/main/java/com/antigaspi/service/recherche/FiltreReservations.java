package com.antigaspi.service.recherche;

import com.antigaspi.model.Reservation;
import com.antigaspi.model.StatutReservation;

import java.time.LocalDate;
import java.util.List;

/**
 * Critères de filtre des réservations d'un commerce. Tous les critères sont facultatifs (null = ignoré).
 *  - statut : statut exact
 *  - du, au : date de la réservation, bornes incluses
 *  - q : mots recherchés dans le code de retrait, le client (prénom, nom, email) et le titre du panier
 */
public class FiltreReservations {

    private final StatutReservation statut;
    private final LocalDate du;
    private final LocalDate au;
    private final String q;

    public FiltreReservations(StatutReservation statut, LocalDate du, LocalDate au, String q) {
        this.statut = statut;
        this.du = du;
        this.au = au;
        this.q = q == null || q.isBlank() ? null : q.trim();
    }

    public static FiltreReservations aucun() {
        return new FiltreReservations(null, null, null, null);
    }

    public StatutReservation getStatut() {
        return statut;
    }

    public LocalDate getDu() {
        return du;
    }

    public LocalDate getAu() {
        return au;
    }

    public String getQ() {
        return q;
    }

    /** Vrai si au moins un critère est renseigné. */
    public boolean estActif() {
        return statut != null || du != null || au != null || q != null;
    }

    /** Garde les réservations qui respectent tous les critères (l'ordre de la liste est conservé). */
    public List<Reservation> appliquer(List<Reservation> reservations) {
        return reservations.stream().filter(this::correspond).toList();
    }

    private boolean correspond(Reservation r) {
        if (statut != null && r.getStatut() != statut) {
            return false;
        }
        LocalDate jour = r.getDateReservation().toLocalDate();
        if (du != null && jour.isBefore(du)) {
            return false;
        }
        if (au != null && jour.isAfter(au)) {
            return false;
        }
        return q == null || TexteUtil.contientTousLesMots(texteRecherche(r), q);
    }

    private static String texteRecherche(Reservation r) {
        return r.getCodeRetrait() + " "
                + r.getUtilisateur().getPrenom() + " " + r.getUtilisateur().getNom() + " "
                + r.getUtilisateur().getEmail() + " "
                + r.getPanier().getTitre();
    }
}
