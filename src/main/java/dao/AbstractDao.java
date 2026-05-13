package dao;

import java.sql.Connection;

/**
 * Classe abstraite parente de toutes les implémentations DAO.
 * Fournit l'accès centralisé à la connexion via ConnexionBD.
 *
 * @param <T> type de l'entité gérée
 */
public abstract class AbstractDao<T> implements IDao<T> {

    // ── Référence au Singleton de connexion ────────────────────
    private final ConnexionBD connexionBD;

    // ── Constructeur ───────────────────────────────────────────
    protected AbstractDao() {
        this.connexionBD = ConnexionBD.getInstance();
    }

    /**
     * Retourne la connexion SQL active.
     * À utiliser dans toutes les méthodes des sous-classes.
     *
     * @return connexion JDBC
     */
    protected Connection getConnection() {
        return connexionBD.getConnection();
    }
}
