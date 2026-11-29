package com.antigaspi.web.admin;

import com.antigaspi.service.ImpactCalculator;
import com.antigaspi.service.StatsService;
import com.antigaspi.service.impl.StatsServiceImpl;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.logging.Level;
import java.util.logging.Logger;

/** Statistiques détaillées de toute la plateforme. */
@WebServlet("/admin/statistiques")
public class StatistiquesAdminServlet extends HttpServlet {

    private static final Logger LOG = Logger.getLogger(StatistiquesAdminServlet.class.getName());
    private static final String VUE = "/WEB-INF/views/admin/statistiques.jsp";

    private final StatsService statsService = new StatsServiceImpl();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        try {
            req.setAttribute("stats", statsService.statsAdmin());
            req.setAttribute("statsDetail", statsService.statsDetailAdmin());
            req.setAttribute("hypotheseKg", ImpactCalculator.KG_PAR_PANIER);
            req.setAttribute("hypotheseCo2", ImpactCalculator.CO2_PAR_KG);
            req.getRequestDispatcher(VUE).forward(req, resp);
        } catch (RuntimeException e) {
            LOG.log(Level.SEVERE, "Erreur technique lors de l'affichage des statistiques admin", e);
            resp.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
        }
    }
}
