package controleur;

import dao.ClientDAOImpl;
import model.Client;
import model.Utilisateur;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.util.List;

/**
 * Servlet de gestion des clients.
 * Les deux profils peuvent consulter et ajouter des clients.
 * Seul le manager peut supprimer un client.
 *
 * GET  ?action=liste    → liste de tous les clients
 * POST ?action=ajouter  → enregistrer un nouveau client
 * POST ?action=supprimer→ supprimer un client (manager uniquement)
 */
@WebServlet("/clients")
public class ClientServlet extends HttpServlet {

    private final ClientDAOImpl clientDAO = new ClientDAOImpl();

    // ── GET ────────────────────────────────────────────────────
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        Utilisateur utilisateur = AccueilServlet.getUtilisateurConnecte(req, resp);
        if (utilisateur == null) return;

        // Récupérer et transmettre la liste des clients
        List<Client> clients = clientDAO.findAll();
        req.setAttribute("clients", clients);
        req.getRequestDispatcher("/WEB-INF/views/clients.jsp").forward(req, resp);
    }

    // ── POST ───────────────────────────────────────────────────
    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        Utilisateur utilisateur = AccueilServlet.getUtilisateurConnecte(req, resp);
        if (utilisateur == null) return;

        String action = req.getParameter("action");

        switch (action) {
            case "ajouter"    -> ajouterClient(req, resp);
            case "supprimer"  -> supprimerClient(req, resp, utilisateur);
            default           -> resp.sendRedirect(req.getContextPath() + "/clients");
        }
    }

    // ── Actions ────────────────────────────────────────────────

    private void ajouterClient(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        try {
            String nom       = req.getParameter("nom").trim();
            String prenom    = req.getParameter("prenom").trim();
            String email     = req.getParameter("email").trim();
            String telephone = req.getParameter("telephone").trim();

            // Vérifier si l'email existe déjà
            if (clientDAO.rechercheClientParMail(email) != null) {
                req.setAttribute("erreur", "Un client avec cet email existe déjà.");
                req.setAttribute("clients", clientDAO.findAll());
                req.getRequestDispatcher("/WEB-INF/views/clients.jsp").forward(req, resp);
                return;
            }

            Client client = new Client(nom, prenom, email, telephone);
            clientDAO.save(client);

            req.getSession().setAttribute("succes", "Client ajouté avec succès !");
            resp.sendRedirect(req.getContextPath() + "/clients");

        } catch (Exception e) {
            req.setAttribute("erreur", "Erreur lors de l'ajout : " + e.getMessage());
            req.setAttribute("clients", clientDAO.findAll());
            req.getRequestDispatcher("/WEB-INF/views/clients.jsp").forward(req, resp);
        }
    }

    private void supprimerClient(HttpServletRequest req, HttpServletResponse resp,
                                 Utilisateur utilisateur)
            throws IOException {
        // Contrôle d'accès : manager uniquement
        if (!utilisateur.isManager()) {
            req.getSession().setAttribute("erreur", "Accès refusé : seul le manager peut supprimer un client.");
            resp.sendRedirect(req.getContextPath() + "/clients");
            return;
        }
        int id = Integer.parseInt(req.getParameter("id"));
        clientDAO.delete(id);
        req.getSession().setAttribute("succes", "Client supprimé avec succès !");
        resp.sendRedirect(req.getContextPath() + "/clients");
    }
}
