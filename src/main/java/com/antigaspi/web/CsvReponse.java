package com.antigaspi.web;

import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

/** Envoie un fichier CSV en téléchargement. */
public final class CsvReponse {

    private CsvReponse() {
    }

    /** nomFichier doit être un nom simple sans guillemet ni accent (voir ExportCsvService.nomFichier). */
    public static void envoyer(HttpServletResponse resp, byte[] contenu, String nomFichier) throws IOException {
        resp.setContentType("text/csv; charset=UTF-8");
        resp.setHeader("Content-Disposition", "attachment; filename=\"" + nomFichier + "\"");
        resp.setHeader("Cache-Control", "no-store"); // données personnelles : pas de copie en cache
        resp.setContentLength(contenu.length);
        resp.getOutputStream().write(contenu);
    }
}
