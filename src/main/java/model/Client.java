package model;

/**
 * Classe représentant un client de l'hôtel LOKIDO SARL.
 * Correspond à la table "client" en base de données.
 */
public class Client {

    // ── Attributs ──────────────────────────────────────────────
    private int    id;
    private String nom;
    private String prenom;
    private String email;
    private String telephone;

    // ── Constructeurs ──────────────────────────────────────────
    public Client() {}

    public Client(int id, String nom, String prenom, String email, String telephone) {
        this.id        = id;
        this.nom       = nom;
        this.prenom    = prenom;
        this.email     = email;
        this.telephone = telephone;
    }

    /** Constructeur sans id (insertion en base) */
    public Client(String nom, String prenom, String email, String telephone) {
        this.nom       = nom;
        this.prenom    = prenom;
        this.email     = email;
        this.telephone = telephone;
    }

    // ── Getters & Setters ──────────────────────────────────────
    public int    getId()         { return id; }
    public void   setId(int id)   { this.id = id; }

    public String getNom()              { return nom; }
    public void   setNom(String nom)    { this.nom = nom; }

    public String getPrenom()               { return prenom; }
    public void   setPrenom(String prenom)  { this.prenom = prenom; }

    public String getEmail()              { return email; }
    public void   setEmail(String email)  { this.email = email; }

    public String getTelephone()                  { return telephone; }
    public void   setTelephone(String telephone)  { this.telephone = telephone; }

    // ── Méthodes métier ────────────────────────────────────────

    /**
     * Retourne le nom complet du client (prénom + nom).
     *
     * @return nom complet formaté
     */
    public String getFullName() {
        return prenom + " " + nom;
    }

    /**
     * Valide que les champs obligatoires sont renseignés.
     *
     * @return true si le client est valide
     */
    public boolean isValid() {
        return nom != null && !nom.isBlank()
            && prenom != null && !prenom.isBlank()
            && email != null && email.contains("@");
    }

    // ── toString ───────────────────────────────────────────────
    @Override
    public String toString() {
        return "Client{" +
               "id=" + id +
               ", nom='" + nom + '\'' +
               ", prenom='" + prenom + '\'' +
               ", email='" + email + '\'' +
               ", telephone='" + telephone + '\'' +
               '}';
    }
}
