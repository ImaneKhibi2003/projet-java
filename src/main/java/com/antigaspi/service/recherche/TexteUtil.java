package com.antigaspi.service.recherche;

import java.text.Normalizer;
import java.util.Locale;
import java.util.regex.Pattern;

/** Outils de recherche de texte : insensible à la casse et aux accents ("patisserie" trouve "Pâtisseries"). */
public final class TexteUtil {

    private static final Pattern ACCENTS = Pattern.compile("\\p{InCombiningDiacriticalMarks}+");

    private TexteUtil() {
    }

    /** Minuscules, sans accents, sans espaces aux extrémités. null donne une chaîne vide. */
    public static String simplifier(String texte) {
        if (texte == null) {
            return "";
        }
        String decompose = Normalizer.normalize(texte, Normalizer.Form.NFD);
        return ACCENTS.matcher(decompose).replaceAll("").toLowerCase(Locale.ROOT).trim();
    }

    /**
     * Vrai si CHAQUE mot de la requête apparaît dans le texte (ordre libre).
     * Une requête vide est toujours satisfaite.
     */
    public static boolean contientTousLesMots(String texte, String requete) {
        String recherche = simplifier(requete);
        if (recherche.isEmpty()) {
            return true;
        }
        String cible = simplifier(texte);
        for (String mot : recherche.split("\\s+")) {
            if (!cible.contains(mot)) {
                return false;
            }
        }
        return true;
    }
}
