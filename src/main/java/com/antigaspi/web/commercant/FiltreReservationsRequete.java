package com.antigaspi.web.commercant;

import com.antigaspi.model.StatutReservation;
import com.antigaspi.service.recherche.FiltreReservations;
import jakarta.servlet.http.HttpServletRequest;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;

/**
 * Filtre des réservations lu dans les paramètres d'une requête : statut, du, au, q.
 * Réutilisé par le tableau de bord et par l'export CSV, pour qu'ils appliquent exactement les mêmes critères.
 * Un paramètre invalide est ignoré et produit un message (getErreurs).
 * Les getters texte (getStatut, getDu, getAu, getQ) servent à réafficher le formulaire.
 */
public class FiltreReservationsRequete {

    private final String statut;
    private final String du;
    private final String au;
    private final String q;
    private final FiltreReservations filtre;
    private final List<String> erreurs;

    private FiltreReservationsRequete(String statut, String du, String au, String q,
                                      FiltreReservations filtre, List<String> erreurs) {
        this.statut = statut;
        this.du = du;
        this.au = au;
        this.q = q;
        this.filtre = filtre;
        this.erreurs = erreurs;
    }

    public static FiltreReservationsRequete lire(HttpServletRequest req) {
        List<String> erreurs = new ArrayList<>();

        String statutTexte = texte(req.getParameter("statut"));
        StatutReservation statut = null;
        if (!statutTexte.isEmpty()) {
            try {
                statut = StatutReservation.valueOf(statutTexte);
            } catch (IllegalArgumentException e) {
                erreurs.add("Statut invalide");
                statutTexte = "";
            }
        }

        String duTexte = texte(req.getParameter("du"));
        String auTexte = texte(req.getParameter("au"));
        LocalDate du = lireDate(duTexte, erreurs);
        LocalDate au = lireDate(auTexte, erreurs);
        if (du == null) {
            duTexte = "";
        }
        if (au == null) {
            auTexte = "";
        }
        if (du != null && au != null && du.isAfter(au)) {
            erreurs.add("La date de début doit être avant la date de fin");
            du = null;
            au = null;
            duTexte = "";
            auTexte = "";
        }

        String q = texte(req.getParameter("q"));
        return new FiltreReservationsRequete(statutTexte, duTexte, auTexte, q,
                new FiltreReservations(statut, du, au, q), erreurs);
    }

    private static LocalDate lireDate(String valeur, List<String> erreurs) {
        if (valeur.isEmpty()) {
            return null;
        }
        try {
            return LocalDate.parse(valeur);
        } catch (DateTimeParseException e) {
            String message = "Date invalide (format aaaa-mm-jj)";
            if (!erreurs.contains(message)) {
                erreurs.add(message);
            }
            return null;
        }
    }

    private static String texte(String valeur) {
        return valeur == null ? "" : valeur.trim();
    }

    public String getStatut() {
        return statut;
    }

    public String getDu() {
        return du;
    }

    public String getAu() {
        return au;
    }

    public String getQ() {
        return q;
    }

    /** Le filtre à appliquer à la liste des réservations. */
    public FiltreReservations getFiltre() {
        return filtre;
    }

    public boolean isActif() {
        return filtre.estActif();
    }

    public List<String> getErreurs() {
        return erreurs;
    }
}
