package dao;

import model.Chambre;
import model.Client;
import model.Reservation;
import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Implémentation DAO pour la gestion des réservations.
 * Toutes les opérations CRUD + méthodes métier avancées.
 */
public class ReservationDAOImpl extends AbstractDao<Reservation> implements IReservationDao {

    // ── DAOs associés (nécessaires pour reconstruire les objets liés) ──
    private final IChambreDao chambreDao;
    private final IClientDao  clientDao;

    // ── Constructeur ───────────────────────────────────────────
    public ReservationDAOImpl() {
        super();
        this.chambreDao = new ChambresDAOImpl();
        this.clientDao  = new ClientDAOImpl();
    }

    // ── Méthode utilitaire : construire une Reservation depuis ResultSet ──
    private Reservation map(ResultSet rs) throws SQLException {
        Chambre chambre = chambreDao.findById(rs.getInt("id_chambre"));
        Client  client  = clientDao.findById(rs.getInt("id_client"));

        Reservation r = new Reservation();
        r.setId(rs.getInt("id"));
        r.setChambre(chambre);
        r.setClient(client);
        r.setDateArrivee(rs.getDate("date_arrivee").toLocalDate());
        r.setDateDepart(rs.getDate("date_depart").toLocalDate());
        r.setMontant(rs.getDouble("montant"));
        r.setStatut(rs.getString("statut"));
        return r;
    }

    // ── CRUD ───────────────────────────────────────────────────

    /**
     * Insère une nouvelle réservation en base de données.
     * Le montant est calculé automatiquement avant insertion.
     */
    @Override
    public void save(Reservation reservation) {
        // Calcul du montant avant insertion
        reservation.calculerMontant();

        String sql = """
            INSERT INTO reservation
              (id_chambre, id_client, date_arrivee, date_depart, montant, statut)
            VALUES (?, ?, ?, ?, ?, ?)
            """;
        try (PreparedStatement ps = getConnection().prepareStatement(sql)) {
            ps.setInt(1, reservation.getChambre().getId());
            ps.setInt(2, reservation.getClient().getId());
            ps.setDate(3, Date.valueOf(reservation.getDateArrivee()));
            ps.setDate(4, Date.valueOf(reservation.getDateDepart()));
            ps.setDouble(5, reservation.getMontant());
            ps.setString(6, reservation.getStatut());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("[ReservationDAOImpl] Erreur lors de save() : " + e.getMessage(), e);
        }
    }

    /**
     * Recherche une réservation par son identifiant.
     */
    @Override
    public Reservation findById(int id) {
        String sql = "SELECT * FROM reservation WHERE id = ?";
        try (PreparedStatement ps = getConnection().prepareStatement(sql)) {
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return map(rs);
        } catch (SQLException e) {
            throw new RuntimeException("[ReservationDAOImpl] Erreur lors de findById() : " + e.getMessage(), e);
        }
        return null;
    }

    /**
     * Retourne toutes les réservations, triées par date d'arrivée décroissante.
     */
    @Override
    public List<Reservation> findAll() {
        List<Reservation> reservations = new ArrayList<>();
        String sql = "SELECT * FROM reservation ORDER BY date_arrivee DESC";
        try (Statement st = getConnection().createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                reservations.add(map(rs));
            }
        } catch (SQLException e) {
            throw new RuntimeException("[ReservationDAOImpl] Erreur lors de findAll() : " + e.getMessage(), e);
        }
        return reservations;
    }

    /**
     * Met à jour une réservation existante (statut, dates, montant).
     */
    @Override
    public void update(Reservation reservation) {
        String sql = """
            UPDATE reservation
            SET id_chambre=?, id_client=?, date_arrivee=?, date_depart=?, montant=?, statut=?
            WHERE id=?
            """;
        try (PreparedStatement ps = getConnection().prepareStatement(sql)) {
            ps.setInt(1, reservation.getChambre().getId());
            ps.setInt(2, reservation.getClient().getId());
            ps.setDate(3, Date.valueOf(reservation.getDateArrivee()));
            ps.setDate(4, Date.valueOf(reservation.getDateDepart()));
            ps.setDouble(5, reservation.getMontant());
            ps.setString(6, reservation.getStatut());
            ps.setInt(7, reservation.getId());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("[ReservationDAOImpl] Erreur lors de update() : " + e.getMessage(), e);
        }
    }

    /**
     * Supprime une réservation par son identifiant.
     * (En pratique, on préfère annuler via update() plutôt que supprimer.)
     */
    @Override
    public void delete(int id) {
        String sql = "DELETE FROM reservation WHERE id = ?";
        try (PreparedStatement ps = getConnection().prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("[ReservationDAOImpl] Erreur lors de delete() : " + e.getMessage(), e);
        }
    }

    // ── Méthodes métier ────────────────────────────────────────

    /**
     * Retourne toutes les réservations d'un client donné.
     *
     * @param idClient identifiant du client
     * @return liste des réservations du client
     */
    @Override
    public List<Reservation> getReservationParClient(int idClient) {
        List<Reservation> reservations = new ArrayList<>();
        String sql = "SELECT * FROM reservation WHERE id_client = ? ORDER BY date_arrivee DESC";
        try (PreparedStatement ps = getConnection().prepareStatement(sql)) {
            ps.setInt(1, idClient);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                reservations.add(map(rs));
            }
        } catch (SQLException e) {
            throw new RuntimeException("[ReservationDAOImpl] Erreur getReservationParClient() : " + e.getMessage(), e);
        }
        return reservations;
    }

    /**
     * Calcule le chiffre d'affaires total (somme des montants confirmés).
     *
     * @return total en FCFA, ou 0.0 si aucune réservation confirmée
     */
    @Override
    public double calculerChiffreAffaire() {
        String sql = "SELECT COALESCE(SUM(montant), 0) FROM reservation WHERE statut = 'Confirmée'";
        try (Statement st = getConnection().createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            if (rs.next()) return rs.getDouble(1);
        } catch (SQLException e) {
            throw new RuntimeException("[ReservationDAOImpl] Erreur calculerChiffreAffaire() : " + e.getMessage(), e);
        }
        return 0.0;
    }

    /**
     * Vérifie si une chambre est disponible sur une période donnée.
     * Utilisée avant tout enregistrement de réservation.
     *
     * Logique : il ne doit exister aucune réservation confirmée pour
     * cette chambre dont la période chevauche [debut, fin].
     *
     * @param idChambre identifiant de la chambre
     * @param debut     date d'arrivée souhaitée
     * @param fin       date de départ souhaitée
     * @return true si la chambre est libre
     */
    @Override
    public boolean verifierDisponibilite(int idChambre, LocalDate debut, LocalDate fin) {
        String sql = """
            SELECT COUNT(*) FROM reservation
            WHERE id_chambre = ?
              AND statut = 'Confirmée'
              AND NOT (date_depart <= ? OR date_arrivee >= ?)
            """;
        try (PreparedStatement ps = getConnection().prepareStatement(sql)) {
            ps.setInt(1, idChambre);
            ps.setDate(2, Date.valueOf(debut));
            ps.setDate(3, Date.valueOf(fin));
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return rs.getInt(1) == 0;
        } catch (SQLException e) {
            throw new RuntimeException("[ReservationDAOImpl] Erreur verifierDisponibilite() : " + e.getMessage(), e);
        }
        return false;
    }
}
