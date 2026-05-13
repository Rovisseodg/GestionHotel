package controleur;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;

/**
 * Servlet gérant la déconnexion de l'utilisateur.
 * Invalide la session HttpSession et redirige vers la page de connexion.
 */
@WebServlet("/deconnexion")
public class DeconnexionServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        HttpSession session = req.getSession(false);
        if (session != null) {
            session.invalidate(); // Supprime toutes les données de session
        }
        resp.sendRedirect(req.getContextPath() + "/connexion");
    }
}
