package dao;

import model.Utilisateur;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Implémentation DAO pour la gestion des utilisateurs.
 * Principalement utilisée pour l'authentification (ConnexionServlet).
 */
public class UtilisateurDAOImpl extends AbstractDao<Utilisateur> implements IDao<Utilisateur> {

    // ── Constructeur ───────────────────────────────────────────
    public UtilisateurDAOImpl() {
        super();
    }

    // ── Méthode utilitaire ─────────────────────────────────────
    private Utilisateur map(ResultSet rs) throws SQLException {
        return new Utilisateur(
            rs.getInt("id"),
            rs.getString("login"),
            rs.getString("motdepasse"),
            rs.getString("profil")
        );
    }

    // ── CRUD ───────────────────────────────────────────────────

    @Override
    public void save(Utilisateur u) {
        String sql = "INSERT INTO utilisateur (login, motdepasse, profil) VALUES (?, ?, ?)";
        try (PreparedStatement ps = getConnection().prepareStatement(sql)) {
            ps.setString(1, u.getLogin());
            ps.setString(2, u.getMotdepasse());
            ps.setString(3, u.getProfil());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("[UtilisateurDAOImpl] Erreur save() : " + e.getMessage(), e);
        }
    }

    @Override
    public Utilisateur findById(int id) {
        String sql = "SELECT * FROM utilisateur WHERE id = ?";
        try (PreparedStatement ps = getConnection().prepareStatement(sql)) {
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return map(rs);
        } catch (SQLException e) {
            throw new RuntimeException("[UtilisateurDAOImpl] Erreur findById() : " + e.getMessage(), e);
        }
        return null;
    }

    @Override
    public List<Utilisateur> findAll() {
        List<Utilisateur> liste = new ArrayList<>();
        String sql = "SELECT * FROM utilisateur ORDER BY login";
        try (Statement st = getConnection().createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) liste.add(map(rs));
        } catch (SQLException e) {
            throw new RuntimeException("[UtilisateurDAOImpl] Erreur findAll() : " + e.getMessage(), e);
        }
        return liste;
    }

    @Override
    public void update(Utilisateur u) {
        String sql = "UPDATE utilisateur SET login=?, motdepasse=?, profil=? WHERE id=?";
        try (PreparedStatement ps = getConnection().prepareStatement(sql)) {
            ps.setString(1, u.getLogin());
            ps.setString(2, u.getMotdepasse());
            ps.setString(3, u.getProfil());
            ps.setInt(4, u.getId());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("[UtilisateurDAOImpl] Erreur update() : " + e.getMessage(), e);
        }
    }

    @Override
    public void delete(int id) {
        String sql = "DELETE FROM utilisateur WHERE id = ?";
        try (PreparedStatement ps = getConnection().prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("[UtilisateurDAOImpl] Erreur delete() : " + e.getMessage(), e);
        }
    }

    // ── Méthode métier : Authentification ──────────────────────

    /**
     * Vérifie les identifiants d'un utilisateur pour la connexion.
     * Retourne l'objet Utilisateur si le login/mot de passe correspondent,
     * null sinon.
     *
     * @param login      login saisi
     * @param motdepasse mot de passe saisi
     * @return l'utilisateur authentifié, ou null
     */
    public Utilisateur authentifier(String login, String motdepasse) {
        String sql = "SELECT * FROM utilisateur WHERE login = ? AND motdepasse = ?";
        try (PreparedStatement ps = getConnection().prepareStatement(sql)) {
            ps.setString(1, login);
            ps.setString(2, motdepasse);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return map(rs);
        } catch (SQLException e) {
            throw new RuntimeException("[UtilisateurDAOImpl] Erreur authentifier() : " + e.getMessage(), e);
        }
        return null;
    }
}
