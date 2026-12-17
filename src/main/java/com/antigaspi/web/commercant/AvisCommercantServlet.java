package com.antigaspi.web.commercant;

import com.antigaspi.exception.BusinessException;
import com.antigaspi.model.Commerce;
import com.antigaspi.model.Utilisateur;
import com.antigaspi.service.CommerceService;
import com.antigaspi.service.EvaluationService;
import com.antigaspi.service.impl.CommerceServiceImpl;
import com.antigaspi.service.impl.EvaluationServiceImpl;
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

/** GET /commercant/avis : note moyenne et liste des avis reçus par le commerce du commerçant connecté. */
@WebServlet("/commercant/avis")
public class AvisCommercantServlet extends HttpServlet {

    private static final Logger LOG = Logger.getLogger(AvisCommercantServlet.class.getName());
    private static final String VUE = "/WEB-INF/views/commercant/avis.jsp";

    private final CommerceService commerceService = new CommerceServiceImpl();
    private final EvaluationService evaluationService = new EvaluationServiceImpl();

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
            req.setAttribute("noteCommerce", evaluationService.noteCommerce(commerce.getId()));
            req.setAttribute("avis", evaluationService.listerParCommerce(commerce.getId()));
        } catch (BusinessException e) {
            req.setAttribute(FlashUtil.ERREUR, e.getMessage()); // compte sans commerce
        } catch (RuntimeException e) {
            LOG.log(Level.SEVERE, "Erreur technique lors de l'affichage des avis", e);
            resp.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            return;
        }
        req.getRequestDispatcher(VUE).forward(req, resp);
    }
}
