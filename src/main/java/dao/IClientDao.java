package dao;

import model.Client;

/**
 * Interface DAO spécifique aux clients.
 * Étend IDao avec une méthode de recherche par email.
 */
public interface IClientDao extends IDao<Client> {

    /**
     * Recherche un client par son adresse email.
     *
     * @param email adresse email du client
     * @return le client trouvé, ou null si inexistant
     */
    Client rechercheClientParMail(String email);
}
