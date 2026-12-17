package com.antigaspi.web;

import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

/** Envoie un fichier PDF en téléchargement. */
public final class PdfReponse {

    private PdfReponse() {
    }

    /** nomFichier doit être un nom simple sans guillemet ni accent (voir RecuPdfService.nomFichier). */
    public static void envoyer(HttpServletResponse resp, byte[] contenu, String nomFichier) throws IOException {
        resp.setContentType("application/pdf");
        resp.setHeader("Content-Disposition", "attachment; filename=\"" + nomFichier + "\"");
        resp.setHeader("Cache-Control", "no-store"); // document personnel : pas de copie en cache
        resp.setContentLength(contenu.length);
        resp.getOutputStream().write(contenu);
    }
}
