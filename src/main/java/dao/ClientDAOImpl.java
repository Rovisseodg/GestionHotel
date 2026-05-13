package dao;

import model.Client;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Implémentation DAO pour la gestion des clients.
 * Toutes les opérations CRUD + recherche par email.
 */
public class ClientDAOImpl extends AbstractDao<Client> implements IClientDao {

    // ── Constructeur ───────────────────────────────────────────
    public ClientDAOImpl() {
        super();
    }

    // ── Méthode utilitaire : construire un Client depuis ResultSet ──
    private Client map(ResultSet rs) throws SQLException {
        return new Client(
            rs.getInt("id"),
            rs.getString("nom"),
            rs.getString("prenom"),
            rs.getString("email"),
            rs.getString("telephone")
        );
    }

    // ── CRUD ───────────────────────────────────────────────────

    /**
     * Insère un nouveau client en base de données.
     */
    @Override
    public void save(Client client) {
        String sql = "INSERT INTO client (nom, prenom, email, telephone) VALUES (?, ?, ?, ?)";
        try (PreparedStatement ps = getConnection().prepareStatement(sql)) {
            ps.setString(1, client.getNom());
            ps.setString(2, client.getPrenom());
            ps.setString(3, client.getEmail());
            ps.setString(4, client.getTelephone());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("[ClientDAOImpl] Erreur lors de save() : " + e.getMessage(), e);
        }
    }

    /**
     * Recherche un client par son identifiant.
     */
    @Override
    public Client findById(int id) {
        String sql = "SELECT * FROM client WHERE id = ?";
        try (PreparedStatement ps = getConnection().prepareStatement(sql)) {
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return map(rs);
        } catch (SQLException e) {
            throw new RuntimeException("[ClientDAOImpl] Erreur lors de findById() : " + e.getMessage(), e);
        }
        return null;
    }

    /**
     * Retourne tous les clients enregistrés.
     */
    @Override
    public List<Client> findAll() {
        List<Client> clients = new ArrayList<>();
        String sql = "SELECT * FROM client ORDER BY nom, prenom";
        try (Statement st = getConnection().createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                clients.add(map(rs));
            }
        } catch (SQLException e) {
            throw new RuntimeException("[ClientDAOImpl] Erreur lors de findAll() : " + e.getMessage(), e);
        }
        return clients;
    }

    /**
     * Met à jour les informations d'un client existant.
     */
    @Override
    public void update(Client client) {
        String sql = "UPDATE client SET nom=?, prenom=?, email=?, telephone=? WHERE id=?";
        try (PreparedStatement ps = getConnection().prepareStatement(sql)) {
            ps.setString(1, client.getNom());
            ps.setString(2, client.getPrenom());
            ps.setString(3, client.getEmail());
            ps.setString(4, client.getTelephone());
            ps.setInt(5, client.getId());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("[ClientDAOImpl] Erreur lors de update() : " + e.getMessage(), e);
        }
    }

    /**
     * Supprime un client par son identifiant.
     * Réservé au profil manager (contrôle effectué dans le Servlet).
     */
    @Override
    public void delete(int id) {
        String sql = "DELETE FROM client WHERE id = ?";
        try (PreparedStatement ps = getConnection().prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("[ClientDAOImpl] Erreur lors de delete() : " + e.getMessage(), e);
        }
    }

    // ── Méthode métier ─────────────────────────────────────────

    /**
     * Recherche un client par son adresse email (unique en base).
     *
     * @param email adresse email à rechercher
     * @return le client correspondant, ou null si non trouvé
     */
    @Override
    public Client rechercheClientParMail(String email) {
        String sql = "SELECT * FROM client WHERE email = ?";
        try (PreparedStatement ps = getConnection().prepareStatement(sql)) {
            ps.setString(1, email);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return map(rs);
        } catch (SQLException e) {
            throw new RuntimeException("[ClientDAOImpl] Erreur rechercheClientParMail() : " + e.getMessage(), e);
        }
        return null;
    }
}
