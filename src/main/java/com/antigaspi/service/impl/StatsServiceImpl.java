package com.antigaspi.service.impl;

import com.antigaspi.dao.CommerceDao;
import com.antigaspi.dao.PanierDao;
import com.antigaspi.dao.ReservationDao;
import com.antigaspi.dao.RetraitDao;
import com.antigaspi.dao.UtilisateurDao;
import com.antigaspi.dao.impl.CommerceDaoImpl;
import com.antigaspi.dao.impl.PanierDaoImpl;
import com.antigaspi.dao.impl.ReservationDaoImpl;
import com.antigaspi.dao.impl.RetraitDaoImpl;
import com.antigaspi.dao.impl.UtilisateurDaoImpl;
import com.antigaspi.exception.BusinessException;
import com.antigaspi.model.Commerce;
import com.antigaspi.model.Panier;
import com.antigaspi.model.Reservation;
import com.antigaspi.model.StatutReservation;
import com.antigaspi.service.ImpactCalculator;
import com.antigaspi.service.StatsService;
import com.antigaspi.service.dto.ImpactStats;
import com.antigaspi.service.dto.LigneTopPanier;
import com.antigaspi.service.dto.StatsAdmin;
import com.antigaspi.service.dto.StatsCommercant;
import com.antigaspi.service.dto.StatsDetail;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Définitions : invendusSauves = somme des quantités des réservations RETIREE ;
 * chiffreAffaires = somme de prixReduit x quantite des réservations RETIREE.
 * Le Clock est injectable pour que les tests des "14 derniers jours" soient indépendants de la date du jour.
 */
public class StatsServiceImpl implements StatsService {

    private static final int NB_JOURS = 14;
    private static final int TAILLE_TOP = 5;
    private static final DateTimeFormatter FORMAT_JOUR = DateTimeFormatter.ofPattern("dd/MM");

    private final UtilisateurDao utilisateurDao;
    private final CommerceDao commerceDao;
    private final PanierDao panierDao;
    private final ReservationDao reservationDao;
    private final RetraitDao retraitDao;
    private final Clock horloge;

    public StatsServiceImpl() {
        this(new UtilisateurDaoImpl(), new CommerceDaoImpl(), new PanierDaoImpl(),
                new ReservationDaoImpl(), new RetraitDaoImpl());
    }

    public StatsServiceImpl(UtilisateurDao utilisateurDao, CommerceDao commerceDao, PanierDao panierDao,
                            ReservationDao reservationDao, RetraitDao retraitDao) {
        this(utilisateurDao, commerceDao, panierDao, reservationDao, retraitDao, Clock.systemDefaultZone());
    }

    public StatsServiceImpl(UtilisateurDao utilisateurDao, CommerceDao commerceDao, PanierDao panierDao,
                            ReservationDao reservationDao, RetraitDao retraitDao, Clock horloge) {
        this.utilisateurDao = utilisateurDao;
        this.commerceDao = commerceDao;
        this.panierDao = panierDao;
        this.reservationDao = reservationDao;
        this.retraitDao = retraitDao;
        this.horloge = horloge;
    }

    // ---------------------------------------------------------------- statistiques simples

    @Override
    public StatsCommercant statsCommercant(Long commercantId) {
        Commerce commerce = commerceDe(commercantId);
        int nbPaniers = panierDao.findByCommerce(commerce.getId()).size();
        List<Reservation> reservations = reservationDao.findByCommerce(commerce.getId());
        return new StatsCommercant(nbPaniers, reservations.size(),
                chiffreAffaires(reservations), invendusSauves(reservations));
    }

    @Override
    public StatsAdmin statsAdmin() {
        List<Reservation> reservations = reservationDao.findAll();
        return new StatsAdmin(
                utilisateurDao.findAll().size(),
                commerceDao.findAll().size(),
                panierDao.findAll().size(),
                reservations.size(),
                retraitDao.findAll().size(),
                chiffreAffaires(reservations),
                invendusSauves(reservations));
    }

    // ------------------------------------------------------------------- étape 5

    @Override
    public StatsDetail statsDetailCommercant(Long commercantId) {
        Commerce commerce = commerceDe(commercantId);
        return construireDetail(reservationDao.findByCommerce(commerce.getId()));
    }

    @Override
    public StatsDetail statsDetailAdmin() {
        return construireDetail(reservationDao.findAll());
    }

    @Override
    public ImpactStats impactClient(Long clientId) {
        return ImpactCalculator.calculer(reservationDao.findByUtilisateur(clientId));
    }

    // ------------------------------------------------------------------- outils

    private Commerce commerceDe(Long commercantId) {
        return commerceDao.findByProprietaire(commercantId)
                .orElseThrow(() -> new BusinessException("Aucun commerce n'est associé à votre compte"));
    }

    private StatsDetail construireDetail(List<Reservation> reservations) {
        LocalDate aujourdhui = LocalDate.now(horloge);

        // réservations créées par jour sur les 14 derniers jours (du plus ancien au plus récent)
        List<String> jours = new ArrayList<>();
        List<Integer> parJour = new ArrayList<>();
        for (int i = NB_JOURS - 1; i >= 0; i--) {
            LocalDate jour = aujourdhui.minusDays(i);
            jours.add(jour.format(FORMAT_JOUR));
            long nb = reservations.stream()
                    .filter(r -> r.getDateReservation().toLocalDate().equals(jour))
                    .count();
            parJour.add((int) nb);
        }

        // répartition par statut : tous les statuts sont présents, même à zéro
        Map<String, Integer> statuts = new LinkedHashMap<>();
        for (StatutReservation statut : StatutReservation.values()) {
            statuts.put(statut.name(), (int) reservations.stream().filter(r -> r.getStatut() == statut).count());
        }

        // paniers les plus retirés
        Map<Long, List<Reservation>> retireesParPanier = reservations.stream()
                .filter(r -> r.getStatut() == StatutReservation.RETIREE)
                .collect(Collectors.groupingBy(r -> r.getPanier().getId()));
        List<LigneTopPanier> top = retireesParPanier.values().stream()
                .map(liste -> {
                    Panier panier = liste.get(0).getPanier();
                    int quantite = liste.stream().mapToInt(Reservation::getQuantite).sum();
                    return new LigneTopPanier(panier.getTitre(), panier.getCommerce().getNom(), quantite,
                            panier.getPrixReduit().multiply(BigDecimal.valueOf(quantite)));
                })
                .sorted(Comparator.comparingInt(LigneTopPanier::getQuantiteRetiree).reversed()
                        .thenComparing(LigneTopPanier::getChiffreAffaires, Comparator.reverseOrder()))
                .limit(TAILLE_TOP)
                .toList();

        return new StatsDetail(jours, parJour, statuts, top, ImpactCalculator.calculer(reservations));
    }

    private static BigDecimal chiffreAffaires(List<Reservation> reservations) {
        return reservations.stream()
                .filter(r -> r.getStatut() == StatutReservation.RETIREE)
                .map(r -> r.getPanier().getPrixReduit().multiply(BigDecimal.valueOf(r.getQuantite())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private static int invendusSauves(List<Reservation> reservations) {
        return reservations.stream()
                .filter(r -> r.getStatut() == StatutReservation.RETIREE)
                .mapToInt(Reservation::getQuantite)
                .sum();
    }
}
