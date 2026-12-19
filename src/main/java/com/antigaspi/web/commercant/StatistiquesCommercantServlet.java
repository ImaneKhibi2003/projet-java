package com.antigaspi.web.commercant;

import com.antigaspi.exception.BusinessException;
import com.antigaspi.model.Commerce;
import com.antigaspi.model.Utilisateur;
import com.antigaspi.service.CommerceService;
import com.antigaspi.service.ImpactCalculator;
import com.antigaspi.service.StatsService;
import com.antigaspi.service.impl.CommerceServiceImpl;
import com.antigaspi.service.impl.StatsServiceImpl;
import com.antigaspi.web.FlashUtil;
import com.antigaspi.web.SessionUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.logging.Level;
import java.util.logging.Logger;

/** Statistiques détaillées du commerce : réservations par jour, statuts, top paniers, impact. */
@WebServlet("/commercant/statistiques")
public class StatistiquesCommercantServlet extends HttpServlet {

    private static final Logger LOG = Logger.getLogger(StatistiquesCommercantServlet.class.getName());
    private static final String VUE = "/WEB-INF/views/commercant/statistiques.jsp";

    private final CommerceService commerceService = new CommerceServiceImpl();
    private final StatsService statsService = new StatsServiceImpl();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        Utilisateur commercant = SessionUtil.utilisateurConnecte(req);
        if (commercant == null) {
            resp.sendRedirect(req.getContextPath() + "/login");
            return;
        }
        try {
            Commerce commerce = commerceService.trouverParProprietaire(commercant.getId());
            req.setAttribute("commerce", commerce);
            req.setAttribute("stats", statsService.statsCommercant(commercant.getId()));
            req.setAttribute("statsDetail", statsService.statsDetailCommercant(commercant.getId()));
            req.setAttribute("hypotheseKg", ImpactCalculator.KG_PAR_PANIER);
            req.setAttribute("hypotheseCo2", ImpactCalculator.CO2_PAR_KG);
        } catch (BusinessException e) {
            req.setAttribute(FlashUtil.ERREUR, e.getMessage()); // compte sans commerce
        } catch (RuntimeException e) {
            LOG.log(Level.SEVERE, "Erreur technique lors de l'affichage des statistiques", e);
            resp.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            return;
        }
        req.getRequestDispatcher(VUE).forward(req, resp);
    }
}
