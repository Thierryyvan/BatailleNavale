package batailleNavale;

public abstract class JoueurAvecGrille extends Joueur {

    private final GrilleNavale grille;

    private static int tailleOuErreur(GrilleNavale grille) {
        if (grille == null) {
            throw new IllegalArgumentException("La grille du joueur est obligatoire.");
        }
        if (!grille.estFlotteComplete()) {
            throw new IllegalArgumentException("La flotte du joueur doit être entièrement placée avant la partie.");
        }
        return grille.getTaille();
    }

    public JoueurAvecGrille(GrilleNavale grille, String nom) {
        super(tailleOuErreur(grille), nom);
        this.grille = grille;
    }

    public JoueurAvecGrille(GrilleNavale grille) {
        super(tailleOuErreur(grille));
        this.grille = grille;
    }

    public GrilleNavale getGrille() {
        return grille;
    }

    @Override
    public int defendre(Coordonnee coordonnee) {
        if (!grille.recoitTir(coordonnee)) {
            throw new IllegalArgumentException(
                "Tir invalide : coordonnée nulle, hors de la grille ou déjà ciblée."
            );
        }

        if (grille.perdu()) return GAMEOVER;
        if (grille.estCoule(coordonnee)) return COULE;
        if (grille.estTouche(coordonnee)) return TOUCHE;
        return A_L_EAU;
    }
}