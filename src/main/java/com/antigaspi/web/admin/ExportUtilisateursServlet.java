package com.antigaspi.web.admin;

import com.antigaspi.model.Role;
import com.antigaspi.model.Utilisateur;
import com.antigaspi.service.UtilisateurService;
import com.antigaspi.service.export.ExportCsvService;
import com.antigaspi.service.impl.UtilisateurServiceImpl;
import com.antigaspi.web.CsvReponse;
import com.antigaspi.web.FlashUtil;
import com.antigaspi.web.SessionUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.time.LocalDate;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * GET /admin/export/utilisateurs : CSV des utilisateurs, avec les mêmes paramètres que le tableau de bord admin
 * (q, role). Les mots de passe ne figurent jamais dans le fichier.
 */
@WebServlet("/admin/export/utilisateurs")
public class ExportUtilisateursServlet extends HttpServlet {

    private static final Logger LOG = Logger.getLogger(ExportUtilisateursServlet.class.getName());

    private final UtilisateurService utilisateurService = new UtilisateurServiceImpl();
    private final ExportCsvService exportService = new ExportCsvService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        Utilisateur admin = SessionUtil.utilisateurConnecte(req);
        if (admin == null) {
            resp.sendRedirect(req.getContextPath() + "/login");
            return;
        }
        if (admin.getRole() != Role.ADMIN) { // en plus du filtre : les données exportées sont sensibles
            resp.sendError(HttpServletResponse.SC_FORBIDDEN);
            return;
        }

        FiltreUtilisateursRequete filtre = FiltreUtilisateursRequete.lire(req);
        if (!filtre.getErreurs().isEmpty()) {
            FlashUtil.erreur(req, String.join(". ", filtre.getErreurs()));
            resp.sendRedirect(req.getContextPath() + "/admin/dashboard");
            return;
        }
        try {
            List<Utilisateur> utilisateurs = filtre.getFiltre().appliquer(utilisateurService.listerTous());
            CsvReponse.envoyer(resp, exportService.utilisateurs(utilisateurs),
                    ExportCsvService.nomFichier("utilisateurs", null, LocalDate.now()));
        } catch (RuntimeException e) {
            LOG.log(Level.SEVERE, "Erreur technique lors de l'export des utilisateurs", e);
            resp.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
        }
    }
}
