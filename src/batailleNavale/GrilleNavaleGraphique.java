package batailleNavale;

import java.awt.Color;

public class GrilleNavaleGraphique extends GrilleNavale {

    private final GrilleGraphique grille;

    public GrilleNavaleGraphique(int taille) {
        this(taille, taille);
    }

    public GrilleNavaleGraphique(int taille, int capaciteNavires) {
        super(taille, capaciteNavires);
        this.grille = new GrilleGraphique(taille);
        grille.colorie(new Coordonnee(0, 0), new Coordonnee(taille - 1, taille - 1), BatailleNavale.BG_COLOR);
        grille.setClicActive(false);
    }

    public GrilleGraphique getGrilleGraphique() {
        return grille;
    }

    public void colorierTouteGrille(Color couleur) {
        if (couleur == null) throw new IllegalArgumentException("La couleur ne peut pas être nulle.");
        grille.colorie(new Coordonnee(0, 0), new Coordonnee(getTaille() - 1, getTaille() - 1), couleur);
    }

    @Override
    public boolean ajouteNavire(Navire navire) {
        if (!super.ajouteNavire(navire)) return false;

        Coordonnee debut = navire.getDebut();
        Coordonnee fin = navire.getFin();
        if (debut.getColonne() == fin.getColonne()) {
            grille.setImageNavireVertical(debut, fin);
        } else {
            grille.setImageNavireHorizontal(debut, fin);
        }
        return true;
    }

    @Override
    public void placementAuto(int[] taillesNavires) {
        super.placementAuto(taillesNavires);
        // Le placement automatique de la classe mère appelle ajouteNavire,
        // qui met également à jour l'affichage graphique.
    }

    @Override
    public boolean recoitTir(Coordonnee coordonnee) {
        if (!super.recoitTir(coordonnee)) return false;

        grille.setImage(coordonnee, estTouche(coordonnee));
        return true;
    }
}