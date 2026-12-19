package com.antigaspi.web.reservation;

import com.antigaspi.model.Utilisateur;
import com.antigaspi.service.ImpactCalculator;
import com.antigaspi.service.StatsService;
import com.antigaspi.service.impl.StatsServiceImpl;
import com.antigaspi.web.SessionUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.logging.Level;
import java.util.logging.Logger;

/** « Mon impact » : ce que le client a sauvé et économisé grâce à ses paniers retirés. */
@WebServlet("/client/impact")
public class ImpactClientServlet extends HttpServlet {

    private static final Logger LOG = Logger.getLogger(ImpactClientServlet.class.getName());
    private static final String VUE = "/WEB-INF/views/reservation/impact.jsp";

    private final StatsService statsService = new StatsServiceImpl();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        Utilisateur client = SessionUtil.utilisateurConnecte(req);
        if (client == null) {
            resp.sendRedirect(req.getContextPath() + "/login");
            return;
        }
        try {
            req.setAttribute("impact", statsService.impactClient(client.getId()));
            req.setAttribute("hypotheseKg", ImpactCalculator.KG_PAR_PANIER);
            req.setAttribute("hypotheseCo2", ImpactCalculator.CO2_PAR_KG);
            req.getRequestDispatcher(VUE).forward(req, resp);
        } catch (RuntimeException e) {
            LOG.log(Level.SEVERE, "Erreur technique lors de l'affichage de l'impact", e);
            resp.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
        }
    }
}
