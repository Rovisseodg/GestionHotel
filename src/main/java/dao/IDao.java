package dao;

import java.util.List;

/**
 * Interface générique définissant les opérations CRUD de base.
 * Toutes les interfaces DAO spécifiques héritent de cette interface.
 *
 * @param <T> type de l'entité (Chambre, Client, Reservation...)
 */
public interface IDao<T> {

    /**
     * Insère une entité en base de données.
     * @param t l'entité à sauvegarder
     */
    void save(T t);

    /**
     * Recherche une entité par son identifiant.
     * @param id identifiant de l'entité
     * @return l'entité trouvée, ou null si inexistante
     */
    T findById(int id);

    /**
     * Retourne toutes les entités de la table.
     * @return liste de toutes les entités
     */
    List<T> findAll();

    /**
     * Met à jour une entité existante en base.
     * @param t l'entité avec les nouvelles valeurs
     */
    void update(T t);

    /**
     * Supprime une entité par son identifiant.
     * @param id identifiant de l'entité à supprimer
     */
    void delete(int id);
}
