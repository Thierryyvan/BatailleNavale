package batailleNavale;

public abstract class Joueur {

    private static final Object VERROU_PARTIES = new Object();

    public static final int TOUCHE = 1;
    public static final int COULE = 2;
    public static final int A_L_EAU = 3;
    public static final int GAMEOVER = 4;

    private Joueur adversaire;
    private int tailleGrille;
    private String nom;
    private boolean partieEnCours;

    public Joueur(int tailleGrille, String nom) {
        verifierTailleGrille(tailleGrille);
        if (nom == null || nom.trim().isEmpty()) {
            throw new IllegalArgumentException("Le nom du joueur est obligatoire");
        }

        this.tailleGrille = tailleGrille;
        this.nom = nom.trim();
        this.adversaire = null;
        this.partieEnCours = false;
    }

    public Joueur(int tailleGrille) {
        verifierTailleGrille(tailleGrille);
        this.tailleGrille = tailleGrille;
        this.nom = "Joueur 1";
        this.adversaire = null;
        this.partieEnCours = false;
    }

    private static void verifierTailleGrille(int tailleGrille) {
        if (tailleGrille < 2 || tailleGrille > 26) {
            throw new IllegalArgumentException("La taille de grille doit être comprise entre 2 et 26");
        }
    }

    public int getTailleGrille() {
        return tailleGrille;
    }

    public String getNom() {
        return nom;
    }

    public void jouerAvec(Joueur j) {
        if (j == null) {
            throw new IllegalArgumentException("Adversaire inexistant");
        }
        if (this == j) {
            throw new IllegalArgumentException("Un joueur ne peut pas jouer contre lui-même");
        }
        if (this.tailleGrille != j.tailleGrille) {
            throw new IllegalArgumentException("Tailles de grilles différentes");
        }
        synchronized (VERROU_PARTIES) {
            if (this.partieEnCours || j.partieEnCours) {
                throw new IllegalStateException("Un des joueurs participe déjà à une partie.");
            }

            this.adversaire = j;
            j.adversaire = this;
            this.partieEnCours = true;
            j.partieEnCours = true;
        }

        try {
            deroulementJeu(this, j);
        } finally {
            synchronized (VERROU_PARTIES) {
                this.partieEnCours = false;
                j.partieEnCours = false;
                this.adversaire = null;
                j.adversaire = null;
            }
        }
    }

    private static void deroulementJeu(Joueur j1, Joueur j2) {
        Joueur attaquant = j1;
        Joueur defenseur = j2;

        while (true) {
            Coordonnee c = attaquant.choixAttaque();
            if (c == null) {
                throw new IllegalStateException("Le joueur " + attaquant.getNom()
                    + " a proposé une coordonnée nulle");
            }

            int res = defenseur.defendre(c);
            if (res != TOUCHE && res != COULE && res != A_L_EAU && res != GAMEOVER) {
                throw new IllegalStateException("État de défense inconnu : " + res);
            }

            attaquant.retourAttaque(c, res);
            defenseur.retourDefense(c, res);

            if (res == GAMEOVER) {
                break;
            }

            Joueur tmp = attaquant;
            attaquant = defenseur;
            defenseur = tmp;
        }
    }

    protected abstract void retourAttaque(Coordonnee c, int etat);

    protected abstract void retourDefense(Coordonnee c, int etat);

    public abstract Coordonnee choixAttaque();

    public abstract int defendre(Coordonnee c);
}