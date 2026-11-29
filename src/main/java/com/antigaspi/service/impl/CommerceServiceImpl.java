package com.antigaspi.service.impl;

import com.antigaspi.dao.CommerceDao;
import com.antigaspi.dao.JpaUtil;
import com.antigaspi.dao.PanierDao;
import com.antigaspi.dao.UtilisateurDao;
import com.antigaspi.dao.impl.CommerceDaoImpl;
import com.antigaspi.dao.impl.PanierDaoImpl;
import com.antigaspi.dao.impl.UtilisateurDaoImpl;
import com.antigaspi.exception.BusinessException;
import com.antigaspi.model.Commerce;
import com.antigaspi.model.Role;
import com.antigaspi.model.Utilisateur;
import com.antigaspi.service.CommerceService;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;

import java.util.List;
import java.util.Set;

/**
 * Gestion des commerces (B3.1).
 *
 * Règles :
 *  - un commerce appartient à un utilisateur COMMERCANT, et un commerçant n'a qu'un seul commerce ;
 *  - le propriétaire ne change jamais lors d'une modification ;
 *  - un commerce qui a des paniers ne peut pas être supprimé (historique et statistiques).
 */
public class CommerceServiceImpl implements CommerceService {

    private static final String MSG_INTROUVABLE = "Commerce introuvable";
    private static final Validator VALIDATOR = Validation.buildDefaultValidatorFactory().getValidator();

    private final CommerceDao commerceDao;
    private final UtilisateurDao utilisateurDao;
    private final PanierDao panierDao;

    public CommerceServiceImpl() {
        this(new CommerceDaoImpl());
    }

    public CommerceServiceImpl(CommerceDao commerceDao) {
        this(commerceDao, new UtilisateurDaoImpl(), new PanierDaoImpl());
    }

    public CommerceServiceImpl(CommerceDao commerceDao, UtilisateurDao utilisateurDao, PanierDao panierDao) {
        this.commerceDao = commerceDao;
        this.utilisateurDao = utilisateurDao;
        this.panierDao = panierDao;
    }

    @Override
    public List<Commerce> listerTous() {
        return commerceDao.findAll();
    }

    @Override
    public Commerce trouverParId(Long id) {
        if (id == null) {
            throw new BusinessException(MSG_INTROUVABLE);
        }
        return commerceDao.findById(id).orElseThrow(() -> new BusinessException(MSG_INTROUVABLE));
    }

    @Override
    public Commerce trouverParProprietaire(Long utilisateurId) {
        if (utilisateurId == null) {
            throw new BusinessException("Aucun commerce n'est associé à votre compte");
        }
        return commerceDao.findByProprietaire(utilisateurId)
                .orElseThrow(() -> new BusinessException("Aucun commerce n'est associé à votre compte"));
    }

    @Override
    public Commerce creer(Commerce source) {
        if (source == null || source.getProprietaire() == null || source.getProprietaire().getId() == null) {
            throw new BusinessException("Le propriétaire du commerce est obligatoire");
        }
        Long proprietaireId = source.getProprietaire().getId();

        return JpaUtil.inTransaction(() -> {
            Utilisateur proprietaire = utilisateurDao.findById(proprietaireId)
                    .orElseThrow(() -> new BusinessException("Utilisateur introuvable"));
            if (proprietaire.getRole() != Role.COMMERCANT) {
                throw new BusinessException("Le propriétaire doit avoir le rôle commerçant");
            }
            if (commerceDao.findByProprietaire(proprietaireId).isPresent()) {
                throw new BusinessException("Ce commerçant possède déjà un commerce");
            }

            // On recopie les champs autorisés : un id envoyé par l'appelant est ignoré
            Commerce commerce = new Commerce();
            recopier(source, commerce);
            commerce.setProprietaire(proprietaire);
            valider(commerce);
            return commerceDao.save(commerce);
        });
    }

    @Override
    public Commerce modifier(Commerce donnees) {
        if (donnees == null || donnees.getId() == null) {
            throw new BusinessException(MSG_INTROUVABLE);
        }
        return JpaUtil.inTransaction(() -> {
            Commerce existant = commerceDao.findById(donnees.getId())
                    .orElseThrow(() -> new BusinessException(MSG_INTROUVABLE));
            recopier(donnees, existant); // le propriétaire n'est jamais modifié
            valider(existant);
            return commerceDao.save(existant);
        });
    }

    @Override
    public void supprimer(Long id) {
        JpaUtil.runInTransaction(() -> {
            if (id == null || commerceDao.findById(id).isEmpty()) {
                throw new BusinessException(MSG_INTROUVABLE);
            }
            if (!panierDao.findByCommerce(id).isEmpty()) {
                throw new BusinessException("Ce commerce a des paniers : il ne peut pas être supprimé");
            }
            commerceDao.deleteById(id);
        });
    }

    // ------------------------------------------------------------------ outils

    private static void recopier(Commerce source, Commerce cible) {
        cible.setNom(texte(source.getNom()));
        cible.setAdresse(texte(source.getAdresse()));
        cible.setVille(texte(source.getVille()));
        cible.setCategorie(texte(source.getCategorie()));
        String telephone = texte(source.getTelephone());
        cible.setTelephone(telephone.isEmpty() ? null : telephone);
    }

    private static void valider(Commerce commerce) {
        Set<ConstraintViolation<Commerce>> violations = VALIDATOR.validate(commerce);
        if (!violations.isEmpty()) {
            throw new BusinessException(violations.iterator().next().getMessage());
        }
    }

    private static String texte(String valeur) {
        return valeur == null ? "" : valeur.trim();
    }
}
