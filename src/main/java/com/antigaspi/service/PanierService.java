package com.antigaspi.service;

import com.antigaspi.model.Panier;

import java.math.BigDecimal;
import java.util.List;

public interface PanierService {

    /**
     * Paniers disponibles filtrés. categorie et prixMax peuvent être null.
     * tri : "prix" (prix réduit croissant) ou "date" (fin de retrait la plus proche d'abord, défaut).
     */
    List<Panier> rechercher(String categorie, BigDecimal prixMax, String tri);

    /**
     * Comme ci-dessus, avec en plus (étape 5) :
     *  - motCle : mots recherchés dans le titre, la description et le nom du commerce (tous les mots doivent
     *    apparaître ; insensible à la casse et aux accents) ;
     *  - ville : ville du commerce (insensible à la casse et aux accents).
     * Tous les critères peuvent être null.
     */
    List<Panier> rechercher(String categorie, BigDecimal prixMax, String tri, String motCle, String ville);

    /** Villes des commerces, sans doublon, par ordre alphabétique (liste déroulante du catalogue). */
    List<String> listerVilles();

    /** Lève BusinessException("Panier introuvable") si l'id est null ou inconnu. */
    Panier trouverParId(Long id);

    List<Panier> listerParCommerce(Long commerceId);

    List<String> listerCategories();

    // Les 3 méthodes ci-dessous vérifient que le commerçant est propriétaire (implémentées avec A4.7)
    Panier creer(Panier p, Long commercantId);

    Panier modifier(Panier p, Long commercantId);

    void supprimer(Long panierId, Long commercantId);
}
