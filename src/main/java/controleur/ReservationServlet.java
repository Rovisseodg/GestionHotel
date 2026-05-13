package controleur;

import dao.ChambresDAOImpl;
import dao.ClientDAOImpl;
import dao.ReservationDAOImpl;
import model.*;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.time.LocalDate;
import java.util.List;

/**
 * Servlet de gestion des réservations.
 * Réceptionniste et manager peuvent créer et consulter.
 * Seul le manager peut annuler une réservation.
 *
 * GET  ?action=liste    → liste de toutes les réservations
 * GET  ?action=form     → formulaire de nouvelle réservation
 * POST ?action=ajouter  → enregistrer une réservation (avec vérif dispo)
 * POST ?action=annuler  → annuler une réservation (manager uniquement)
 */
@WebServlet("/reservations")
public class ReservationServlet extends HttpServlet {

    private final ReservationDAOImpl reservationDAO = new ReservationDAOImpl();
    private final ChambresDAOImpl    chambreDAO     = new ChambresDAOImpl();
    private final ClientDAOImpl      clientDAO      = new ClientDAOImpl();

    // ── GET ────────────────────────────────────────────────────
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        Utilisateur utilisateur = AccueilServlet.getUtilisateurConnecte(req, resp);
        if (utilisateur == null) return;

        String action = req.getParameter("action");
        if (action == null) action = "liste";

        switch (action) {
            case "form" -> {
                // Préparer les listes pour le formulaire
                req.setAttribute("chambres", chambreDAO.findAll());
                req.setAttribute("clients",  clientDAO.findAll());
                req.getRequestDispatcher("/WEB-INF/views/reservations.jsp").forward(req, resp);
            }
            default -> {
                // Lister toutes les réservations
                List<Reservation> reservations = reservationDAO.findAll();
                req.setAttribute("reservations", reservations);
                req.setAttribute("chambres", chambreDAO.findAll());
                req.setAttribute("clients",  clientDAO.findAll());
                req.getRequestDispatcher("/WEB-INF/views/reservations.jsp").forward(req, resp);
            }
        }
    }

    // ── POST ───────────────────────────────────────────────────
    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        Utilisateur utilisateur = AccueilServlet.getUtilisateurConnecte(req, resp);
        if (utilisateur == null) return;

        String action = req.getParameter("action");

        switch (action) {
            case "ajouter"  -> ajouterReservation(req, resp);
            case "annuler"  -> annulerReservation(req, resp, utilisateur);
            default         -> resp.sendRedirect(req.getContextPath() + "/reservations");
        }
    }

    // ── Actions ────────────────────────────────────────────────

    private void ajouterReservation(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        try {
            int       idChambre   = Integer.parseInt(req.getParameter("idChambre"));
            int       idClient    = Integer.parseInt(req.getParameter("idClient"));
            LocalDate dateArrivee = LocalDate.parse(req.getParameter("dateArrivee"));
            LocalDate dateDepart  = LocalDate.parse(req.getParameter("dateDepart"));

            // Validation des dates
            if (!dateDepart.isAfter(dateArrivee)) {
                afficherErreurFormulaire(req, resp,
                    "La date de départ doit être après la date d'arrivée.");
                return;
            }

            // Vérification de la disponibilité de la chambre
            boolean disponible = reservationDAO.verifierDisponibilite(idChambre, dateArrivee, dateDepart);
            if (!disponible) {
                afficherErreurFormulaire(req, resp,
                    "Cette chambre est déjà réservée sur la période sélectionnée.");
                return;
            }

            // Récupérer les objets liés
            Chambre chambre = chambreDAO.findById(idChambre);
            Client  client  = clientDAO.findById(idClient);

            // Créer et sauvegarder la réservation (montant calculé automatiquement)
            Reservation reservation = new Reservation(chambre, client, dateArrivee, dateDepart);
            reservationDAO.save(reservation);

            req.getSession().setAttribute("succes",
                "Réservation enregistrée ! Montant : " + reservation.getMontant() + " FCFA");
            resp.sendRedirect(req.getContextPath() + "/reservations");

        } catch (Exception e) {
            afficherErreurFormulaire(req, resp,
                "Erreur lors de l'enregistrement : " + e.getMessage());
        }
    }

    private void annulerReservation(HttpServletRequest req, HttpServletResponse resp,
                                    Utilisateur utilisateur)
            throws IOException {
        // Contrôle d'accès : manager uniquement
        if (!utilisateur.isManager()) {
            req.getSession().setAttribute("erreur",
                "Accès refusé : seul le manager peut annuler une réservation.");
            resp.sendRedirect(req.getContextPath() + "/reservations");
            return;
        }

        int id = Integer.parseInt(req.getParameter("id"));
        Reservation reservation = reservationDAO.findById(id);

        if (reservation == null) {
            req.getSession().setAttribute("erreur", "Réservation introuvable.");
            resp.sendRedirect(req.getContextPath() + "/reservations");
            return;
        }

        reservation.annuler(); // statut → "Annulée"
        reservationDAO.update(reservation);

        req.getSession().setAttribute("succes", "Réservation annulée avec succès.");
        resp.sendRedirect(req.getContextPath() + "/reservations");
    }

    // ── Utilitaire ─────────────────────────────────────────────

    /** Recharge le formulaire avec un message d'erreur et les listes. */
    private void afficherErreurFormulaire(HttpServletRequest req, HttpServletResponse resp,
                                          String message)
            throws ServletException, IOException {
        req.setAttribute("erreur", message);
        req.setAttribute("chambres", chambreDAO.findAll());
        req.setAttribute("clients",  clientDAO.findAll());
        req.getRequestDispatcher("/WEB-INF/views/reservations.jsp").forward(req, resp);
    }
}
