package model;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

/**
 * Classe représentant une réservation dans l'hôtel LOKIDO SARL.
 * Correspond à la table "reservation" en base de données.
 * Règle métier : montant = prix_nuit × nombre de nuits.
 */
public class Reservation {

    // ── Constantes de statut ───────────────────────────────────
    public static final String STATUT_CONFIRMEE = "Confirmée";
    public static final String STATUT_ANNULEE   = "Annulée";
    public static final String STATUT_TERMINEE  = "Terminée";

    // ── Attributs ──────────────────────────────────────────────
    private int       id;
    private Chambre   chambre;
    private Client    client;
    private LocalDate dateArrivee;
    private LocalDate dateDepart;
    private double    montant;
    private String    statut;

    // ── Constructeurs ──────────────────────────────────────────
    public Reservation() {
        this.statut = STATUT_CONFIRMEE;
    }

    public Reservation(int id, Chambre chambre, Client client,
                       LocalDate dateArrivee, LocalDate dateDepart,
                       double montant, String statut) {
        this.id          = id;
        this.chambre     = chambre;
        this.client      = client;
        this.dateArrivee = dateArrivee;
        this.dateDepart  = dateDepart;
        this.montant     = montant;
        this.statut      = statut;
    }

    /** Constructeur sans id — calcule le montant automatiquement */
    public Reservation(Chambre chambre, Client client,
                       LocalDate dateArrivee, LocalDate dateDepart) {
        this.chambre     = chambre;
        this.client      = client;
        this.dateArrivee = dateArrivee;
        this.dateDepart  = dateDepart;
        this.statut      = STATUT_CONFIRMEE;
        this.montant     = calculerMontant();
    }

    // ── Getters & Setters ──────────────────────────────────────
    public int       getId()             { return id; }
    public void      setId(int id)       { this.id = id; }

    public Chambre   getChambre()               { return chambre; }
    public void      setChambre(Chambre chambre){ this.chambre = chambre; }

    public Client    getClient()              { return client; }
    public void      setClient(Client client) { this.client = client; }

    public LocalDate getDateArrivee()                   { return dateArrivee; }
    public void      setDateArrivee(LocalDate dateArrivee){ this.dateArrivee = dateArrivee; }

    public LocalDate getDateDepart()                  { return dateDepart; }
    public void      setDateDepart(LocalDate dateDepart){ this.dateDepart = dateDepart; }

    public double    getMontant()               { return montant; }
    public void      setMontant(double montant) { this.montant = montant; }

    public String    getStatut()              { return statut; }
    public void      setStatut(String statut) { this.statut = statut; }

    // ── Méthodes métier ────────────────────────────────────────

    /**
     * Calcule le montant de la réservation.
     * Règle : montant = prix_nuit × nombre_de_nuits
     *
     * @return montant calculé en FCFA
     * @throws IllegalStateException si chambre ou dates sont nulles
     */
    public double calculerMontant() {
        if (chambre == null) {
            throw new IllegalStateException("La chambre est requise pour calculer le montant.");
        }
        if (dateArrivee == null || dateDepart == null) {
            throw new IllegalStateException("Les dates sont requises pour calculer le montant.");
        }
        if (!dateDepart.isAfter(dateArrivee)) {
            throw new IllegalArgumentException("La date de départ doit être après la date d'arrivée.");
        }
        long nuits = ChronoUnit.DAYS.between(dateArrivee, dateDepart);
        this.montant = chambre.getPrixNuit() * nuits;
        return this.montant;
    }

    /**
     * Retourne le nombre de nuits de la réservation.
     *
     * @return nombre de nuits
     */
    public long getNombreNuits() {
        if (dateArrivee == null || dateDepart == null) return 0;
        return ChronoUnit.DAYS.between(dateArrivee, dateDepart);
    }

    /**
     * Vérifie si la réservation est active (statut = Confirmée).
     *
     * @return true si confirmée
     */
    public boolean isActive() {
        return STATUT_CONFIRMEE.equals(this.statut);
    }

    /**
     * Annule la réservation (réservé au profil manager).
     */
    public void annuler() {
        this.statut = STATUT_ANNULEE;
    }

    // ── toString ───────────────────────────────────────────────
    @Override
    public String toString() {
        return "Reservation{" +
               "id=" + id +
               ", chambre=" + (chambre != null ? chambre.getNumero() : "null") +
               ", client=" + (client != null ? client.getFullName() : "null") +
               ", dateArrivee=" + dateArrivee +
               ", dateDepart=" + dateDepart +
               ", montant=" + montant +
               ", statut='" + statut + '\'' +
               '}';
    }
}
