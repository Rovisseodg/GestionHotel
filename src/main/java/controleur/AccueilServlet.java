package controleur;

import dao.ReservationDAOImpl;
import model.Utilisateur;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;

/**
 * Servlet de la page d'accueil.
 * Vérifie que l'utilisateur est connecté, puis affiche
 * les statistiques et les modules accessibles selon le profil.
 */
@WebServlet("/accueil")
public class AccueilServlet extends HttpServlet {

    private final ReservationDAOImpl reservationDAO = new ReservationDAOImpl();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        // Vérification de la session
        Utilisateur utilisateur = getUtilisateurConnecte(req, resp);
        if (utilisateur == null) return;

        // Statistiques pour le tableau de bord
        double chiffreAffaire = reservationDAO.calculerChiffreAffaire();
        int    nbReservations = reservationDAO.findAll().size();

        req.setAttribute("chiffreAffaire", chiffreAffaire);
        req.setAttribute("nbReservations", nbReservations);

        req.getRequestDispatcher("/WEB-INF/views/accueil.jsp").forward(req, resp);
    }

    /**
     * Vérifie si un utilisateur est connecté.
     * Si non, redirige vers la page de connexion et retourne null.
     */
    public static Utilisateur getUtilisateurConnecte(HttpServletRequest req, HttpServletResponse resp)
            throws IOException {
        HttpSession session = req.getSession(false);
        if (session == null || session.getAttribute("utilisateur") == null) {
            resp.sendRedirect(req.getContextPath() + "/connexion");
            return null;
        }
        return (Utilisateur) session.getAttribute("utilisateur");
    }
}
