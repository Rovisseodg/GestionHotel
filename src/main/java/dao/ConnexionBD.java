package dao;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Classe Singleton gérant la connexion à la base de données PostgreSQL.
 * Une seule instance est créée et réutilisée dans toute l'application.
 */
public class ConnexionBD {

    // ── Paramètres de connexion ────────────────────────────────
    private static final String URL      = "jdbc:postgresql://localhost:5432/hotel";
    private static final String USER     = "postgres";
    private static final String PASSWORD = "Rovisse74"; // À adapter

    // ── Instance unique (Singleton) ────────────────────────────
    private static ConnexionBD instance;
    private Connection connection;

    // ── Constructeur privé ─────────────────────────────────────
    private ConnexionBD() {
        try {
            Class.forName("org.postgresql.Driver");
            this.connection = DriverManager.getConnection(URL, USER, PASSWORD);
            System.out.println("[ConnexionBD] Connexion établie avec succès.");
        } catch (ClassNotFoundException e) {
            throw new RuntimeException("[ConnexionBD] Driver PostgreSQL introuvable.", e);
        } catch (SQLException e) {
            throw new RuntimeException("[ConnexionBD] Échec de la connexion à la base.", e);
        }
    }

    /**
     * Retourne l'instance unique de ConnexionBD (Singleton thread-safe).
     *
     * @return instance unique
     */
    public static synchronized ConnexionBD getInstance() {
        if (instance == null) {
            instance = new ConnexionBD();
        }
        return instance;
    }

    /**
     * Retourne la connexion SQL active.
     * Recrée la connexion si elle a été fermée ou perdue.
     *
     * @return objet Connection JDBC
     */
    public Connection getConnection() {
        try {
            if (connection == null || connection.isClosed()) {
                System.out.println("[ConnexionBD] Reconnexion en cours...");
                connection = DriverManager.getConnection(URL, USER, PASSWORD);
            }
        } catch (SQLException e) {
            throw new RuntimeException("[ConnexionBD] Impossible de rétablir la connexion.", e);
        }
        return connection;
    }

    /**
     * Ferme proprement la connexion à la base de données.
     */
    public void fermer() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
                System.out.println("[ConnexionBD] Connexion fermée.");
            }
        } catch (SQLException e) {
            System.err.println("[ConnexionBD] Erreur lors de la fermeture : " + e.getMessage());
        }
    }
}
