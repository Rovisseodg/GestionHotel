package dao;

import model.Chambre;
import java.time.LocalDate;
import java.util.List;

/**
 * Interface DAO spécifique aux chambres.
 * Étend IDao avec une méthode métier de recherche par disponibilité.
 */
public interface IChambreDao extends IDao<Chambre> {

    /**
     * Retourne la liste des chambres disponibles sur une période donnée.
     * Une chambre est disponible si elle n'a aucune réservation confirmée
     * qui chevauche la période [debut, fin].
     *
     * @param debut date de début de séjour
     * @param fin   date de fin de séjour
     * @return liste des chambres disponibles
     */
    List<Chambre> rechercheDisponible(LocalDate debut, LocalDate fin);
}
