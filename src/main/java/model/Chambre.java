package model;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

/**
 * Classe représentant une chambre de l'hôtel LOKIDO SARL.
 * Correspond à la table "chambre" en base de données.
 */
public class Chambre {

    // ── Attributs ──────────────────────────────────────────────
    private int     id;
    private String  numero;
    private String  type;        // Standard | Double | Suite
    private double  prixNuit;
    private boolean disponible;

    // ── Constructeurs ──────────────────────────────────────────
    public Chambre() {}

    public Chambre(int id, String numero, String type, double prixNuit, boolean disponible) {
        this.id         = id;
        this.numero     = numero;
        this.type       = type;
        this.prixNuit   = prixNuit;
        this.disponible = disponible;
    }

    /** Constructeur sans id (insertion en base) */
    public Chambre(String numero, String type, double prixNuit) {
        this.numero     = numero;
        this.type       = type;
        this.prixNuit   = prixNuit;
        this.disponible = true;
    }

    // ── Getters & Setters ──────────────────────────────────────
    public int     getId()          { return id; }
    public void    setId(int id)    { this.id = id; }

    public String  getNumero()              { return numero; }
    public void    setNumero(String numero) { this.numero = numero; }

    public String  getType()            { return type; }
    public void    setType(String type) { this.type = type; }

    public double  getPrixNuit()               { return prixNuit; }
    public void    setPrixNuit(double prixNuit) { this.prixNuit = prixNuit; }

    public boolean isDisponible()                  { return disponible; }
    public void    setDisponible(boolean disponible){ this.disponible = disponible; }

    // ── Méthodes métier ────────────────────────────────────────

    /**
     * Vérifie si la chambre est disponible sur une période donnée.
     * Cette méthode effectue une vérification locale (sans requête SQL).
     * La vérification réelle se fait via ChambreDAOImpl.rechercheDisponible().
     *
     * @param debut  date de début de la période
     * @param fin    date de fin de la période
     * @return true si la chambre est disponible et la période est valide
     */
    public boolean isDisponible(LocalDate debut, LocalDate fin) {
        if (debut == null || fin == null) {
            throw new IllegalArgumentException("Les dates ne peuvent pas être nulles.");
        }
        if (!fin.isAfter(debut)) {
            throw new IllegalArgumentException("La date de fin doit être après la date de début.");
        }
        return this.disponible;
    }

    /**
     * Calcule le nombre de nuits entre deux dates.
     *
     * @param debut date d'arrivée
     * @param fin   date de départ
     * @return nombre de nuits
     */
    public long nombreNuits(LocalDate debut, LocalDate fin) {
        return ChronoUnit.DAYS.between(debut, fin);
    }

    // ── toString ───────────────────────────────────────────────
    @Override
    public String toString() {
        return "Chambre{" +
               "id=" + id +
               ", numero='" + numero + '\'' +
               ", type='" + type + '\'' +
               ", prixNuit=" + prixNuit +
               ", disponible=" + disponible +
               '}';
    }
}
