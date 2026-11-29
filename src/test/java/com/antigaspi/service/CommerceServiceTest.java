package com.antigaspi.service;

import com.antigaspi.dao.CommerceDao;
import com.antigaspi.dao.JpaUtil;
import com.antigaspi.dao.UtilisateurDao;
import com.antigaspi.dao.impl.CommerceDaoImpl;
import com.antigaspi.dao.impl.UtilisateurDaoImpl;
import com.antigaspi.exception.BusinessException;
import com.antigaspi.model.Commerce;
import com.antigaspi.model.Role;
import com.antigaspi.model.Utilisateur;
import com.antigaspi.security.PasswordUtil;
import com.antigaspi.service.impl.CommerceServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Données de démo : commerces 1 à 3 (propriétaires 2, 3, 4), tous avec des paniers ; 5 = Sara (client).
 */
class CommerceServiceTest {

    private CommerceService service;
    private CommerceDao commerceDao;
    private UtilisateurDao utilisateurDao;

    @BeforeEach
    void preparer() {
        JpaUtil.reinitialiserBase();
        service = new CommerceServiceImpl();
        commerceDao = new CommerceDaoImpl();
        utilisateurDao = new UtilisateurDaoImpl();
    }

    /** Un commerçant sans commerce. */
    private Utilisateur nouveauCommercant(String email) {
        Utilisateur u = new Utilisateur();
        u.setNom("Test");
        u.setPrenom("Commerçant");
        u.setEmail(email);
        u.setMotDePasseHash(PasswordUtil.hash("password123"));
        u.setRole(Role.COMMERCANT);
        return utilisateurDao.save(u);
    }

    private Commerce modele(Utilisateur proprietaire) {
        Commerce c = new Commerce();
        c.setNom("Épicerie du coin");
        c.setAdresse("3 rue des Orangers");
        c.setVille("Rabat");
        c.setCategorie("Épicerie");
        c.setTelephone("0537000000");
        c.setProprietaire(proprietaire);
        return c;
    }

    private String erreurCreer(Commerce c) {
        return assertThrows(BusinessException.class, () -> service.creer(c)).getMessage();
    }

    // ---------------------------------------------------------------- creer

    @Test
    void creerCasNominal() {
        Utilisateur proprietaire = nouveauCommercant("nouveau@antigaspi.ma");

        Commerce cree = service.creer(modele(proprietaire));

        assertNotNull(cree.getId());
        Commerce relu = commerceDao.findByProprietaire(proprietaire.getId()).orElseThrow();
        assertEquals("Épicerie du coin", relu.getNom());
        assertEquals("Rabat", relu.getVille());
        assertEquals(4, service.listerTous().size());
    }

    @Test
    void creerIgnoreUnIdEnvoyeParLAppelant() {
        Commerce c = modele(nouveauCommercant("id@antigaspi.ma"));
        c.setId(1L); // tenterait d'écraser la boulangerie

        Commerce cree = service.creer(c);

        assertNotEquals(1L, cree.getId().longValue());
        assertEquals("Boulangerie Al Baraka", commerceDao.findById(1L).orElseThrow().getNom());
    }

    @Test
    void creerRefuseSansProprietaire() {
        assertEquals("Le propriétaire du commerce est obligatoire", erreurCreer(modele(null)));
        assertEquals("Le propriétaire du commerce est obligatoire", erreurCreer(null));
    }

    @Test
    void creerRefuseUnProprietaireInconnu() {
        Utilisateur fantome = new Utilisateur();
        fantome.setId(9999L);
        assertEquals("Utilisateur introuvable", erreurCreer(modele(fantome)));
    }

    @Test
    void creerRefuseUnProprietaireQuiNEstPasCommercant() {
        Utilisateur sara = utilisateurDao.findById(5L).orElseThrow();
        assertEquals("Le propriétaire doit avoir le rôle commerçant", erreurCreer(modele(sara)));
    }

    @Test
    void creerRefuseUnCommercantQuiADejaUnCommerce() {
        Utilisateur boulanger = utilisateurDao.findById(2L).orElseThrow();
        assertEquals("Ce commerçant possède déjà un commerce", erreurCreer(modele(boulanger)));
    }

    @Test
    void creerRefuseLesChampsInvalides() {
        Utilisateur proprietaire = nouveauCommercant("invalide@antigaspi.ma");

        Commerce sansNom = modele(proprietaire);
        sansNom.setNom("   ");
        assertEquals("Le nom du commerce est obligatoire", erreurCreer(sansNom));

        Commerce sansVille = modele(proprietaire);
        sansVille.setVille(null);
        assertEquals("La ville est obligatoire", erreurCreer(sansVille));

        assertEquals(3, service.listerTous().size());
    }

    // ------------------------------------------------------------- modifier

    @Test
    void modifierMetAJourLesChampsEtGardeLeProprietaire() {
        Commerce donnees = new Commerce();
        donnees.setId(1L);
        donnees.setNom("  Boulangerie Nouvelle  ");
        donnees.setAdresse("99 avenue Mohammed V");
        donnees.setVille("Casablanca");
        donnees.setCategorie("Boulangerie");
        donnees.setTelephone("");
        donnees.setProprietaire(utilisateurDao.findById(5L).orElseThrow()); // doit être ignoré

        service.modifier(donnees);

        Commerce relu = commerceDao.findById(1L).orElseThrow();
        assertEquals("Boulangerie Nouvelle", relu.getNom());
        assertEquals("99 avenue Mohammed V", relu.getAdresse());
        assertNull(relu.getTelephone());
        assertTrue(commerceDao.findByProprietaire(2L).isPresent(), "le propriétaire d'origine est conservé");
        assertTrue(commerceDao.findByProprietaire(5L).isEmpty(), "Sara ne devient pas propriétaire");
    }

    @Test
    void modifierRefuseUnCommerceInconnuOuSansId() {
        Commerce inconnu = modele(null);
        inconnu.setId(9999L);
        assertEquals("Commerce introuvable",
                assertThrows(BusinessException.class, () -> service.modifier(inconnu)).getMessage());
        assertEquals("Commerce introuvable",
                assertThrows(BusinessException.class, () -> service.modifier(modele(null))).getMessage());
    }

    @Test
    void modifierRefuseUnChampInvalideEtLaisseLaBaseIntacte() {
        Commerce donnees = new Commerce();
        donnees.setId(1L);
        donnees.setNom("");
        donnees.setAdresse("12 rue Hassan II");
        donnees.setVille("Casablanca");
        donnees.setCategorie("Boulangerie");

        assertEquals("Le nom du commerce est obligatoire",
                assertThrows(BusinessException.class, () -> service.modifier(donnees)).getMessage());
        assertEquals("Boulangerie Al Baraka", commerceDao.findById(1L).orElseThrow().getNom());
    }

    // ------------------------------------------------------------ supprimer

    @Test
    void supprimerRefuseUnCommerceQuiADesPaniers() {
        assertEquals("Ce commerce a des paniers : il ne peut pas être supprimé",
                assertThrows(BusinessException.class, () -> service.supprimer(1L)).getMessage());
        assertTrue(commerceDao.findById(1L).isPresent());
    }

    @Test
    void supprimerUnCommerceSansPanier() {
        Commerce cree = service.creer(modele(nouveauCommercant("vide@antigaspi.ma")));

        service.supprimer(cree.getId());

        assertTrue(commerceDao.findById(cree.getId()).isEmpty());
        assertEquals(3, service.listerTous().size());
    }

    @Test
    void supprimerRefuseUnCommerceInconnu() {
        assertEquals("Commerce introuvable",
                assertThrows(BusinessException.class, () -> service.supprimer(9999L)).getMessage());
        assertEquals("Commerce introuvable",
                assertThrows(BusinessException.class, () -> service.supprimer(null)).getMessage());
    }

    // ------------------------------------------------------------- lectures

    @Test
    void lesLecturesRestentCorrectes() {
        assertEquals("Boulangerie Al Baraka", service.trouverParProprietaire(2L).getNom());
        assertEquals("Commerce introuvable",
                assertThrows(BusinessException.class, () -> service.trouverParId(9999L)).getMessage());
        assertEquals("Aucun commerce n'est associé à votre compte",
                assertThrows(BusinessException.class, () -> service.trouverParProprietaire(5L)).getMessage());
    }
}
