package controleur;

import dao.UtilisateurDAOImpl;
import model.Utilisateur;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;

/**
 * Servlet gérant la connexion et la déconnexion des utilisateurs.
 * GET  → affiche le formulaire de connexion (connexion.jsp)
 * POST → vérifie les identifiants et crée la session HttpSession
 */
@WebServlet("/connexion")
public class ConnexionServlet extends HttpServlet {

    private final UtilisateurDAOImpl utilisateurDAO = new UtilisateurDAOImpl();

    // ── GET : afficher le formulaire de connexion ──────────────
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        // Si l'utilisateur est déjà connecté, rediriger vers l'accueil
        HttpSession session = req.getSession(false);
        if (session != null && session.getAttribute("utilisateur") != null) {
            resp.sendRedirect(req.getContextPath() + "/accueil");
            return;
        }
        req.getRequestDispatcher("/WEB-INF/views/connexion.jsp").forward(req, resp);
    }

    // ── POST : traiter le formulaire de connexion ──────────────
    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        String login      = req.getParameter("login");
        String motdepasse = req.getParameter("motdepasse");

        // Validation des champs
        if (login == null || login.isBlank() || motdepasse == null || motdepasse.isBlank()) {
            req.setAttribute("erreur", "Veuillez renseigner votre login et mot de passe.");
            req.getRequestDispatcher("/WEB-INF/views/connexion.jsp").forward(req, resp);
            return;
        }

        // Authentification via DAO
        Utilisateur utilisateur = utilisateurDAO.authentifier(login.trim(), motdepasse);

        if (utilisateur != null) {
            // Connexion réussie : créer la session
            HttpSession session = req.getSession(true);
            session.setAttribute("utilisateur", utilisateur);
            session.setMaxInactiveInterval(30 * 60); // 30 minutes
            resp.sendRedirect(req.getContextPath() + "/accueil");
        } else {
            // Identifiants incorrects
            req.setAttribute("erreur", "Login ou mot de passe incorrect.");
            req.getRequestDispatcher("/WEB-INF/views/connexion.jsp").forward(req, resp);
        }
    }
}
