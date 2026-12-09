package batailleNavale;

public abstract class JoueurAvecGrille extends Joueur {

    private GrilleNavale grille;

    private static int tailleOuErreur(GrilleNavale g) {
        if (g == null) {
            throw new IllegalArgumentException("Grille nulle");
        }
        return g.getTaille();
    }

    public JoueurAvecGrille(GrilleNavale g, String nom) {
        super(tailleOuErreur(g), nom);
        this.grille = g;
    }

    public JoueurAvecGrille(GrilleNavale g) {
        super(tailleOuErreur(g));
        this.grille = g;
    }

    public GrilleNavale getGrille() {
        return grille;
    }

    @Override
    public int defendre(Coordonnee c) {
        // Un tir invalide ne doit pas être interprété comme un tir dans l'eau.
        // La grille refuse les coordonnées nulles, hors limites ou déjà ciblées.
        if (!grille.recoitTir(c)) {
            throw new IllegalArgumentException(
                "Tir invalide : coordonnée nulle, hors de la grille ou déjà ciblée"
            );
        }

        if (grille.perdu()) {
            return GAMEOVER;
        }
        if (grille.estCoule(c)) {
            return COULE;
        }
        if (grille.estTouche(c)) {
            return TOUCHE;
        }
        return A_L_EAU;
    }
}