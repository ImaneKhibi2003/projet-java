package com.antigaspi.web.commercant;

import com.antigaspi.exception.BusinessException;
import com.antigaspi.model.Commerce;
import com.antigaspi.model.Reservation;
import com.antigaspi.model.Role;
import com.antigaspi.model.Utilisateur;
import com.antigaspi.service.CommerceService;
import com.antigaspi.service.ReservationService;
import com.antigaspi.service.export.ExportCsvService;
import com.antigaspi.service.impl.CommerceServiceImpl;
import com.antigaspi.service.impl.ReservationServiceImpl;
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
 * GET /commercant/export/reservations : CSV des réservations du commerce du commerçant connecté.
 * Mêmes paramètres que le tableau de bord (statut, du, au, q) : le fichier contient exactement ce que l'écran affiche.
 */
@WebServlet("/commercant/export/reservations")
public class ExportReservationsServlet extends HttpServlet {

    private static final Logger LOG = Logger.getLogger(ExportReservationsServlet.class.getName());

    private final CommerceService commerceService = new CommerceServiceImpl();
    private final ReservationService reservationService = new ReservationServiceImpl();
    private final ExportCsvService exportService = new ExportCsvService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        Utilisateur commercant = SessionUtil.utilisateurConnecte(req);
        if (commercant == null) {
            resp.sendRedirect(req.getContextPath() + "/login");
            return;
        }
        if (commercant.getRole() != Role.COMMERCANT) { // en plus du filtre : les données exportées sont sensibles
            resp.sendError(HttpServletResponse.SC_FORBIDDEN);
            return;
        }

        String retour = req.getContextPath() + "/commercant/dashboard";
        FiltreReservationsRequete filtre = FiltreReservationsRequete.lire(req);
        if (!filtre.getErreurs().isEmpty()) {
            // un filtre invalide ne doit pas produire silencieusement un fichier plus gros que prévu
            FlashUtil.erreur(req, String.join(". ", filtre.getErreurs()));
            resp.sendRedirect(retour);
            return;
        }
        try {
            Commerce commerce = commerceService.trouverParProprietaire(commercant.getId());
            List<Reservation> reservations = filtre.getFiltre()
                    .appliquer(reservationService.listerParCommerce(commerce.getId()));
            CsvReponse.envoyer(resp, exportService.reservations(reservations),
                    ExportCsvService.nomFichier("reservations", commerce.getNom(), LocalDate.now()));
        } catch (BusinessException e) {
            FlashUtil.erreur(req, e.getMessage());
            resp.sendRedirect(retour);
        } catch (RuntimeException e) {
            LOG.log(Level.SEVERE, "Erreur technique lors de l'export des réservations", e);
            resp.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
        }
    }
}
