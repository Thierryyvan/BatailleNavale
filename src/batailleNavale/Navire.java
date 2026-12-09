package batailleNavale;

import java.util.Arrays;

public class Navire {

    private final Coordonnee debut;
    private final Coordonnee fin;
    private final Coordonnee[] partiesTouchees;
    private int nbTouchees;

    public Navire(Coordonnee debut, int longueur, boolean estVertical) {
        if (debut == null) {
            throw new IllegalArgumentException("La coordonnée de départ ne peut pas être nulle.");
        }
        if (longueur < 1 || longueur > 26) {
            throw new IllegalArgumentException("La longueur doit être comprise entre 1 et 26.");
        }

        int derniereLigne = debut.getLigne() + (estVertical ? longueur - 1 : 0);
        int derniereColonne = debut.getColonne() + (estVertical ? 0 : longueur - 1);
        if (derniereLigne > 25 || derniereColonne > 25) {
            throw new IllegalArgumentException("Le navire dépasse les limites maximales des coordonnées.");
        }

        this.debut = new Coordonnee(debut.getLigne(), debut.getColonne());
        this.fin = new Coordonnee(derniereLigne, derniereColonne);
        this.partiesTouchees = new Coordonnee[longueur];
        this.nbTouchees = 0;
    }

    public Coordonnee getDebut() {
        return debut;
    }

    public Coordonnee getFin() {
        return fin;
    }

    /** Retourne une copie pour empêcher la modification de l'état interne du navire. */
    public Coordonnee[] getPartiesTouchees() {
        return Arrays.copyOf(partiesTouchees, nbTouchees);
    }

    private boolean estVertical() {
        return debut.getColonne() == fin.getColonne();
    }

    @Override
    public String toString() {
        int longueur = estVertical()
            ? fin.getLigne() - debut.getLigne() + 1
            : fin.getColonne() - debut.getColonne() + 1;
        return "Navire(" + debut + ", " + longueur + ", " + (estVertical() ? "vertical" : "horizontal") + ")";
    }

    public boolean contient(Coordonnee c) {
        return c != null
            && c.getLigne() >= debut.getLigne() && c.getLigne() <= fin.getLigne()
            && c.getColonne() >= debut.getColonne() && c.getColonne() <= fin.getColonne();
    }

    public boolean chevauche(Navire autre) {
        if (autre == null) return false;
        return autre.fin.getLigne() >= debut.getLigne()
            && fin.getLigne() >= autre.debut.getLigne()
            && autre.fin.getColonne() >= debut.getColonne()
            && fin.getColonne() >= autre.debut.getColonne();
    }

    /** Deux navires ne peuvent ni se chevaucher ni être adjacents orthogonalement. */
    public boolean touche(Navire autre) {
        if (autre == null) return false;
        if (chevauche(autre)) return true;

        for (int ligne = debut.getLigne(); ligne <= fin.getLigne(); ligne++) {
            for (int colonne = debut.getColonne(); colonne <= fin.getColonne(); colonne++) {
                Coordonnee actuelle = new Coordonnee(ligne, colonne);
                for (int autreLigne = autre.debut.getLigne(); autreLigne <= autre.fin.getLigne(); autreLigne++) {
                    for (int autreColonne = autre.debut.getColonne(); autreColonne <= autre.fin.getColonne(); autreColonne++) {
                        if (actuelle.voisine(new Coordonnee(autreLigne, autreColonne))) return true;
                    }
                }
            }
        }
        return false;
    }

    public boolean recoitTir(Coordonnee c) {
        if (!contient(c)) return false;
        if (!estTouche(c)) {
            partiesTouchees[nbTouchees++] = c;
        }
        return true;
    }

    public boolean estTouche(Coordonnee c) {
        if (c == null) return false;
        for (int i = 0; i < nbTouchees; i++) {
            if (partiesTouchees[i].equals(c)) return true;
        }
        return false;
    }

    public boolean estTouche() {
        return nbTouchees > 0;
    }

    public boolean estCoule() {
        return nbTouchees == partiesTouchees.length;
    }
}