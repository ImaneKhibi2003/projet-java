package com.antigaspi.web.reservation;

import com.antigaspi.exception.BusinessException;
import com.antigaspi.model.Utilisateur;
import com.antigaspi.service.EvaluationService;
import com.antigaspi.service.impl.EvaluationServiceImpl;
import com.antigaspi.web.FlashUtil;
import com.antigaspi.web.SessionUtil;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * POST /client/evaluer  (reservationId, note, commentaire)
 * Le client est toujours celui de la session, jamais un identifiant envoyé par le formulaire.
 * Dans tous les cas, redirection vers /client/reservations (modèle Post/Redirect/Get).
 */
@WebServlet("/client/evaluer")
public class EvaluationServlet extends HttpServlet {

    private static final Logger LOG = Logger.getLogger(EvaluationServlet.class.getName());

    private final EvaluationService evaluationService = new EvaluationServiceImpl();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        resp.sendRedirect(req.getContextPath() + "/client/reservations");
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        Utilisateur client = SessionUtil.utilisateurConnecte(req);
        if (client == null) {
            resp.sendRedirect(req.getContextPath() + "/login");
            return;
        }
        try {
            Long reservationId = lireLong(req.getParameter("reservationId"), "Réservation invalide");
            int note = lireEntier(req.getParameter("note"), "La note doit être comprise entre 1 et 5");
            evaluationService.evaluer(client.getId(), reservationId, note, req.getParameter("commentaire"));
            FlashUtil.succes(req, "Merci pour votre avis !");
        } catch (BusinessException e) {
            FlashUtil.erreur(req, e.getMessage());
        } catch (RuntimeException e) {
            LOG.log(Level.SEVERE, "Erreur technique lors de l'enregistrement d'un avis", e);
            resp.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            return;
        }
        resp.sendRedirect(req.getContextPath() + "/client/reservations");
    }

    private static Long lireLong(String valeur, String messageErreur) {
        try {
            return Long.valueOf(valeur.trim());
        } catch (RuntimeException e) { // null ou format invalide
            throw new BusinessException(messageErreur);
        }
    }

    private static int lireEntier(String valeur, String messageErreur) {
        try {
            return Integer.parseInt(valeur.trim());
        } catch (RuntimeException e) {
            throw new BusinessException(messageErreur);
        }
    }
}
