package model;

/**
 * Classe représentant un utilisateur du système (réceptionniste ou manager).
 * Correspond à la table "utilisateur" en base de données.
 * Utilisée pour l'authentification via HttpSession.
 */
public class Utilisateur {

    // ── Constantes de profil ───────────────────────────────────
    public static final String PROFIL_MANAGER         = "manager";
    public static final String PROFIL_RECEPTIONNISTE  = "receptionniste";

    // ── Attributs ──────────────────────────────────────────────
    private int    id;
    private String login;
    private String motdepasse;
    private String profil;

    // ── Constructeurs ──────────────────────────────────────────
    public Utilisateur() {}

    public Utilisateur(int id, String login, String motdepasse, String profil) {
        this.id         = id;
        this.login      = login;
        this.motdepasse = motdepasse;
        this.profil     = profil;
    }

    /** Constructeur sans id (insertion en base) */
    public Utilisateur(String login, String motdepasse, String profil) {
        this.login      = login;
        this.motdepasse = motdepasse;
        this.profil     = profil;
    }

    // ── Getters & Setters ──────────────────────────────────────
    public int    getId()         { return id; }
    public void   setId(int id)   { this.id = id; }

    public String getLogin()              { return login; }
    public void   setLogin(String login)  { this.login = login; }

    public String getMotdepasse()                   { return motdepasse; }
    public void   setMotdepasse(String motdepasse)  { this.motdepasse = motdepasse; }

    public String getProfil()               { return profil; }
    public void   setProfil(String profil)  { this.profil = profil; }

    // ── Méthodes métier ────────────────────────────────────────

    /**
     * Vérifie si l'utilisateur est un manager.
     * Le manager peut annuler des réservations et supprimer des clients.
     *
     * @return true si profil = "manager"
     */
    public boolean isManager() {
        return PROFIL_MANAGER.equals(this.profil);
    }

    /**
     * Vérifie si l'utilisateur est un réceptionniste.
     *
     * @return true si profil = "receptionniste"
     */
    public boolean isReceptionniste() {
        return PROFIL_RECEPTIONNISTE.equals(this.profil);
    }

    /**
     * Vérifie que les champs obligatoires sont renseignés.
     *
     * @return true si l'utilisateur est valide
     */
    public boolean isValid() {
        return login != null && !login.isBlank()
            && motdepasse != null && !motdepasse.isBlank()
            && (PROFIL_MANAGER.equals(profil) || PROFIL_RECEPTIONNISTE.equals(profil));
    }

    // ── toString ───────────────────────────────────────────────
    @Override
    public String toString() {
        return "Utilisateur{" +
               "id=" + id +
               ", login='" + login + '\'' +
               ", profil='" + profil + '\'' +
               '}';
    }
}
