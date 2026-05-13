package dao;

import model.Reservation;
import java.time.LocalDate;
import java.util.List;

/**
 * Interface DAO spécifique aux réservations.
 * Étend IDao avec des méthodes métier avancées.
 */
public interface IReservationDao extends IDao<Reservation> {

    /**
     * Retourne toutes les réservations d'un client donné.
     *
     * @param idClient identifiant du client
     * @return liste des réservations du client
     */
    List<Reservation> getReservationParClient(int idClient);

    /**
     * Calcule le chiffre d'affaires total de l'hôtel,
     * c'est-à-dire la somme des montants de toutes les réservations confirmées.
     *
     * @return chiffre d'affaires en FCFA
     */
    double calculerChiffreAffaire();

    /**
     * Vérifie si une chambre est disponible sur une période donnée.
     * Utilisée avant l'enregistrement d'une nouvelle réservation.
     *
     * @param idChambre identifiant de la chambre
     * @param debut     date d'arrivée souhaitée
     * @param fin       date de départ souhaitée
     * @return true si la chambre est libre sur la période
     */
    boolean verifierDisponibilite(int idChambre, LocalDate debut, LocalDate fin);
}
