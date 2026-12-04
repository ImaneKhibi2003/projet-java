package com.antigaspi.web.reservation;

import com.antigaspi.exception.BusinessException;
import com.antigaspi.model.Reservation;
import com.antigaspi.model.Role;
import com.antigaspi.model.Utilisateur;
import com.antigaspi.service.ReservationService;
import com.antigaspi.service.export.RecuPdfService;
import com.antigaspi.service.impl.ReservationServiceImpl;
import com.antigaspi.web.FlashUtil;
import com.antigaspi.web.PdfReponse;
import com.antigaspi.web.SessionUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * GET /client/recu?reservationId=ID : reçu PDF d'une réservation du client connecté.
 * Une réservation qui n'existe pas et une réservation d'un autre client reçoivent la même réponse (404) :
 * on ne révèle pas l'existence des réservations des autres.
 */
@WebServlet("/client/recu")
public class RecuServlet extends HttpServlet {

    private static final Logger LOG = Logger.getLogger(RecuServlet.class.getName());

    private final ReservationService reservationService = new ReservationServiceImpl();
    private final RecuPdfService recuService = new RecuPdfService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        Utilisateur client = SessionUtil.utilisateurConnecte(req);
        if (client == null) {
            resp.sendRedirect(req.getContextPath() + "/login");
            return;
        }
        if (client.getRole() != Role.CLIENT) {
            resp.sendError(HttpServletResponse.SC_FORBIDDEN);
            return;
        }

        Long reservationId = lireId(req.getParameter("reservationId"));
        if (reservationId == null) {
            resp.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }
        try {
            // on cherche parmi les réservations DU CLIENT : c'est ce qui garantit qu'il ne lit que les siennes
            Reservation reservation = reservationService.listerParClient(client.getId()).stream()
                    .filter(r -> r.getId().equals(reservationId))
                    .findFirst()
                    .orElse(null);
            if (reservation == null) {
                resp.sendError(HttpServletResponse.SC_NOT_FOUND);
                return;
            }
            PdfReponse.envoyer(resp, recuService.genererRecu(reservation), RecuPdfService.nomFichier(reservation));
        } catch (BusinessException e) { // réservation annulée ou expirée
            FlashUtil.erreur(req, e.getMessage());
            resp.sendRedirect(req.getContextPath() + "/client/reservations");
        } catch (RuntimeException e) {
            LOG.log(Level.SEVERE, "Erreur technique lors de la génération du reçu", e);
            resp.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
        }
    }

    private static Long lireId(String valeur) {
        try {
            return valeur == null ? null : Long.valueOf(valeur.trim());
        } catch (NumberFormatException e) {
            return null;
        }
    }
}
