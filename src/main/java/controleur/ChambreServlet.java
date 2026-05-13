package controleur;

import dao.ChambresDAOImpl;
import model.Chambre;
import model.Utilisateur;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.util.List;

/**
 * Servlet de gestion des chambres.
 * Accessible aux deux profils (manager et réceptionniste).
 *
 * GET  ?action=liste    → liste de toutes les chambres
 * GET  ?action=form     → formulaire d'ajout
 * POST ?action=ajouter  → enregistrer une nouvelle chambre
 * POST ?action=modifier → mettre à jour une chambre
 * POST ?action=supprimer→ supprimer une chambre (manager seulement)
 */
@WebServlet("/chambres")
public class ChambreServlet extends HttpServlet {

    private final ChambresDAOImpl chambreDAO = new ChambresDAOImpl();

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
                // Formulaire d'ajout vide
                req.getRequestDispatcher("/WEB-INF/views/chambres.jsp").forward(req, resp);
            }
            case "modifier" -> {
                // Pré-remplir le formulaire avec les données existantes
                int id = Integer.parseInt(req.getParameter("id"));
                Chambre chambre = chambreDAO.findById(id);
                req.setAttribute("chambreAModifier", chambre);
                req.getRequestDispatcher("/WEB-INF/views/chambres.jsp").forward(req, resp);
            }
            default -> {
                // Lister toutes les chambres
                List<Chambre> chambres = chambreDAO.findAll();
                req.setAttribute("chambres", chambres);
                req.getRequestDispatcher("/WEB-INF/views/chambres.jsp").forward(req, resp);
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
            case "ajouter" -> ajouterChambre(req, resp);
            case "modifier" -> modifierChambre(req, resp);
            case "supprimer" -> supprimerChambre(req, resp, utilisateur);
            default -> resp.sendRedirect(req.getContextPath() + "/chambres");
        }
    }

    // ── Actions ────────────────────────────────────────────────

    private void ajouterChambre(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        try {
            String numero    = req.getParameter("numero").trim();
            String type      = req.getParameter("type");
            double prixNuit  = Double.parseDouble(req.getParameter("prixNuit"));

            Chambre chambre = new Chambre(numero, type, prixNuit);
            chambreDAO.save(chambre);

            req.getSession().setAttribute("succes", "Chambre ajoutée avec succès !");
            resp.sendRedirect(req.getContextPath() + "/chambres");

        } catch (NumberFormatException e) {
            req.setAttribute("erreur", "Le prix par nuit doit être un nombre valide.");
            req.getRequestDispatcher("/WEB-INF/views/chambres.jsp").forward(req, resp);
        } catch (Exception e) {
            req.setAttribute("erreur", "Erreur lors de l'ajout : " + e.getMessage());
            req.getRequestDispatcher("/WEB-INF/views/chambres.jsp").forward(req, resp);
        }
    }

    private void modifierChambre(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        try {
            int    id          = Integer.parseInt(req.getParameter("id"));
            String numero      = req.getParameter("numero").trim();
            String type        = req.getParameter("type");
            double prixNuit    = Double.parseDouble(req.getParameter("prixNuit"));
            boolean disponible = "on".equals(req.getParameter("disponible"));

            Chambre chambre = new Chambre(id, numero, type, prixNuit, disponible);
            chambreDAO.update(chambre);

            req.getSession().setAttribute("succes", "Chambre modifiée avec succès !");
            resp.sendRedirect(req.getContextPath() + "/chambres");

        } catch (Exception e) {
            req.setAttribute("erreur", "Erreur lors de la modification : " + e.getMessage());
            req.getRequestDispatcher("/WEB-INF/views/chambres.jsp").forward(req, resp);
        }
    }

    private void supprimerChambre(HttpServletRequest req, HttpServletResponse resp,
                                  Utilisateur utilisateur)
            throws IOException {
        // Seul le manager peut supprimer une chambre
        if (!utilisateur.isManager()) {
            req.getSession().setAttribute("erreur", "Accès refusé : seul le manager peut supprimer une chambre.");
            resp.sendRedirect(req.getContextPath() + "/chambres");
            return;
        }
        int id = Integer.parseInt(req.getParameter("id"));
        chambreDAO.delete(id);
        req.getSession().setAttribute("succes", "Chambre supprimée avec succès !");
        resp.sendRedirect(req.getContextPath() + "/chambres");
    }
}
