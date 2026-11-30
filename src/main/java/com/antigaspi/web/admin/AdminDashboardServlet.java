package com.antigaspi.web.admin;

import com.antigaspi.model.Utilisateur;
import com.antigaspi.service.StatsService;
import com.antigaspi.service.UtilisateurService;
import com.antigaspi.service.impl.StatsServiceImpl;
import com.antigaspi.service.impl.UtilisateurServiceImpl;
import com.antigaspi.web.FlashUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Tableau de bord de l'administrateur : statistiques globales et liste des utilisateurs,
 * avec recherche (paramètres q et role).
 */
@WebServlet("/admin/dashboard")
public class AdminDashboardServlet extends HttpServlet {

    private static final Logger LOG = Logger.getLogger(AdminDashboardServlet.class.getName());
    private static final String VUE = "/WEB-INF/views/admin/dashboard.jsp";

    private final StatsService statsService = new StatsServiceImpl();
    private final UtilisateurService utilisateurService = new UtilisateurServiceImpl();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        try {
            FiltreUtilisateursRequete filtre = FiltreUtilisateursRequete.lire(req);
            List<Utilisateur> tous = utilisateurService.listerTous();

            req.setAttribute("stats", statsService.statsAdmin());
            req.setAttribute("utilisateurs", filtre.getFiltre().appliquer(tous)); // liste déjà filtrée
            req.setAttribute("nbUtilisateursTotal", tous.size());
            req.setAttribute("filtre", filtre);                                    // valeurs à réafficher
            if (!filtre.getErreurs().isEmpty()) {
                req.setAttribute(FlashUtil.ERREUR, String.join(". ", filtre.getErreurs()));
            }
            req.getRequestDispatcher(VUE).forward(req, resp);
        } catch (RuntimeException e) {
            LOG.log(Level.SEVERE, "Erreur technique lors de l'affichage du tableau de bord admin", e);
            resp.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
        }
    }
}
