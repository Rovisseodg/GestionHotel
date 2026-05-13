package dao;

import model.Chambre;
import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Implémentation DAO pour la gestion des chambres.
 * Toutes les opérations CRUD + recherche de disponibilité.
 */
public class ChambresDAOImpl extends AbstractDao<Chambre> implements IChambreDao {

    // ── Constructeur ───────────────────────────────────────────
    public ChambresDAOImpl() {
        super();
    }

    // ── Méthode utilitaire : construire un objet Chambre depuis ResultSet ──
    private Chambre map(ResultSet rs) throws SQLException {
        return new Chambre(
            rs.getInt("id"),
            rs.getString("numero"),
            rs.getString("type"),
            rs.getDouble("prix_nuit"),
            rs.getBoolean("disponible")
        );
    }

    // ── CRUD ───────────────────────────────────────────────────

    /**
     * Insère une nouvelle chambre en base de données.
     */
    @Override
    public void save(Chambre chambre) {
        String sql = "INSERT INTO chambre (numero, type, prix_nuit, disponible) VALUES (?, ?, ?, ?)";
        try (PreparedStatement ps = getConnection().prepareStatement(sql)) {
            ps.setString(1, chambre.getNumero());
            ps.setString(2, chambre.getType());
            ps.setDouble(3, chambre.getPrixNuit());
            ps.setBoolean(4, chambre.isDisponible());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("[ChambresDAOImpl] Erreur lors de save() : " + e.getMessage(), e);
        }
    }

    /**
     * Recherche une chambre par son identifiant.
     */
    @Override
    public Chambre findById(int id) {
        String sql = "SELECT * FROM chambre WHERE id = ?";
        try (PreparedStatement ps = getConnection().prepareStatement(sql)) {
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return map(rs);
        } catch (SQLException e) {
            throw new RuntimeException("[ChambresDAOImpl] Erreur lors de findById() : " + e.getMessage(), e);
        }
        return null;
    }

    /**
     * Retourne toutes les chambres de l'hôtel.
     */
    @Override
    public List<Chambre> findAll() {
        List<Chambre> chambres = new ArrayList<>();
        String sql = "SELECT * FROM chambre ORDER BY numero";
        try (Statement st = getConnection().createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                chambres.add(map(rs));
            }
        } catch (SQLException e) {
            throw new RuntimeException("[ChambresDAOImpl] Erreur lors de findAll() : " + e.getMessage(), e);
        }
        return chambres;
    }

    /**
     * Met à jour les informations d'une chambre existante.
     */
    @Override
    public void update(Chambre chambre) {
        String sql = "UPDATE chambre SET numero=?, type=?, prix_nuit=?, disponible=? WHERE id=?";
        try (PreparedStatement ps = getConnection().prepareStatement(sql)) {
            ps.setString(1, chambre.getNumero());
            ps.setString(2, chambre.getType());
            ps.setDouble(3, chambre.getPrixNuit());
            ps.setBoolean(4, chambre.isDisponible());
            ps.setInt(5, chambre.getId());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("[ChambresDAOImpl] Erreur lors de update() : " + e.getMessage(), e);
        }
    }

    /**
     * Supprime une chambre par son identifiant.
     */
    @Override
    public void delete(int id) {
        String sql = "DELETE FROM chambre WHERE id = ?";
        try (PreparedStatement ps = getConnection().prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("[ChambresDAOImpl] Erreur lors de delete() : " + e.getMessage(), e);
        }
    }

    // ── Méthode métier ─────────────────────────────────────────

    /**
     * Retourne les chambres disponibles sur une période donnée.
     * Une chambre est disponible si elle n'a aucune réservation confirmée
     * dont la période chevauche [debut, fin].
     *
     * Logique SQL de chevauchement :
     *   NOT (date_depart <= debut OR date_arrivee >= fin)
     *
     * @param debut date d'arrivée souhaitée
     * @param fin   date de départ souhaité
     * @return liste des chambres disponibles
     */
    @Override
    public List<Chambre> rechercheDisponible(LocalDate debut, LocalDate fin) {
        List<Chambre> disponibles = new ArrayList<>();
        String sql = """
            SELECT * FROM chambre
            WHERE disponible = TRUE
              AND id NOT IN (
                  SELECT id_chambre FROM reservation
                  WHERE statut = 'Confirmée'
                    AND NOT (date_depart <= ? OR date_arrivee >= ?)
              )
            ORDER BY numero
            """;
        try (PreparedStatement ps = getConnection().prepareStatement(sql)) {
            ps.setDate(1, Date.valueOf(debut));
            ps.setDate(2, Date.valueOf(fin));
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                disponibles.add(map(rs));
            }
        } catch (SQLException e) {
            throw new RuntimeException("[ChambresDAOImpl] Erreur rechercheDisponible() : " + e.getMessage(), e);
        }
        return disponibles;
    }
}
