package com.antigaspi.service;

import com.antigaspi.service.impl.ReservationServiceImpl;
import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.annotation.WebListener;

import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Tâche planifiée d'expiration (B3.5).
 *
 * Tomcat ne gère pas les EJB (@Schedule) : on utilise un ScheduledExecutorService démarré
 * au lancement de l'application par ce ServletContextListener et arrêté à sa fermeture.
 * Toutes les 15 minutes, les réservations dont la fenêtre de retrait est dépassée passent
 * à EXPIREE (stock rendu) et les paniers périmés passent à EXPIRE.
 */
@WebListener
public class ExpirationJob implements ServletContextListener {

    private static final Logger LOG = Logger.getLogger(ExpirationJob.class.getName());

    /** Délai avant le premier passage, puis période entre deux passages (en minutes). */
    static final long DELAI_INITIAL_MIN = 1;
    static final long PERIODE_MIN = 15;

    private ScheduledExecutorService planificateur;

    @Override
    public void contextInitialized(ServletContextEvent sce) {
        ReservationService service = new ReservationServiceImpl();
        planificateur = Executors.newSingleThreadScheduledExecutor(r -> {
            Thread t = new Thread(r, "expiration-job");
            t.setDaemon(true); // ne bloque pas l'arrêt de Tomcat
            return t;
        });
        planificateur.scheduleAtFixedRate(() -> executer(service), DELAI_INITIAL_MIN, PERIODE_MIN, TimeUnit.MINUTES);
        LOG.info("ExpirationJob démarré (toutes les " + PERIODE_MIN + " minutes)");
    }

    /** Un passage. Ne doit jamais laisser remonter d'exception : cela arrêterait toute la planification. */
    static void executer(ReservationService service) {
        try {
            int nb = service.expirerReservations();
            if (nb > 0) {
                LOG.info(nb + " réservation(s) expirée(s)");
            }
        } catch (RuntimeException e) {
            LOG.log(Level.SEVERE, "Échec du traitement d'expiration", e);
        }
    }

    @Override
    public void contextDestroyed(ServletContextEvent sce) {
        if (planificateur != null) {
            planificateur.shutdownNow();
            LOG.info("ExpirationJob arrêté");
        }
    }
}
