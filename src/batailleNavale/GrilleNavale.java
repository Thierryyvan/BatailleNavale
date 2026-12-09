package batailleNavale;

import java.util.Random;

/**
 * Grille de bataille navale : placement des navires et suivi des tirs reçus.
 */
public class GrilleNavale {
    private static final int MAX_TENTATIVES_PLACEMENT = 10000;

    private final Navire[] navires;
    private int nbNavires;
    private final int taille;
    private final Coordonnee[] tirsRecus;
    private int nbTirsRecus;

    public GrilleNavale(int taille, int[] taillesNavires) {
        verifierTailleGrille(taille);
        verifierTaillesNavires(taillesNavires, taille);
        this.taille = taille;
        this.navires = new Navire[taillesNavires.length];
        this.tirsRecus = new Coordonnee[taille * taille];
        placementAuto(taillesNavires);
    }

    /** Crée une grille disposant d'une capacité de navires à remplir ensuite. */
    public GrilleNavale(int taille, int capaciteNavires) {
        verifierTailleGrille(taille);
        if (capaciteNavires <= 0) {
            throw new IllegalArgumentException("La capacité doit prévoir au moins un navire.");
        }
        this.taille = taille;
        this.navires = new Navire[capaciteNavires];
        this.tirsRecus = new Coordonnee[taille * taille];
    }

    private static void verifierTailleGrille(int taille) {
        if (taille < 2 || taille > 26) {
            throw new IllegalArgumentException("La taille de la grille doit être comprise entre 2 et 26.");
        }
    }

    private static void verifierTaillesNavires(int[] taillesNavires, int tailleGrille) {
        if (taillesNavires == null || taillesNavires.length == 0) {
            throw new IllegalArgumentException("La flotte doit contenir au moins un navire.");
        }
        for (int tailleNavire : taillesNavires) {
            if (tailleNavire < 1 || tailleNavire > tailleGrille) {
                throw new IllegalArgumentException(
                    "Chaque navire doit mesurer entre 1 et " + tailleGrille + " cases."
                );
            }
        }
    }

    @Override
    public String toString() {
        StringBuilder affichage = new StringBuilder("   ");
        for (int colonne = 0; colonne < taille; colonne++) {
            affichage.append(' ').append((char) ('A' + colonne)).append(' ');
        }

        for (int ligne = 0; ligne < taille; ligne++) {
            affichage.append('\n');
            if (ligne + 1 < 10) affichage.append(' ');
            affichage.append(ligne + 1).append(' ');
            for (int colonne = 0; colonne < taille; colonne++) {
                Coordonnee coordonnee = new Coordonnee(ligne, colonne);
                boolean navirePresent = false;
                boolean touche = false;
                for (int i = 0; i < nbNavires; i++) {
                    if (navires[i].contient(coordonnee)) {
                        navirePresent = true;
                        touche = navires[i].estTouche(coordonnee);
                        break;
                    }
                }
                char symbole = '.';
                if (estDansTirsRecus(coordonnee)) symbole = touche ? 'X' : 'O';
                else if (navirePresent) symbole = '#';
                affichage.append(' ').append(symbole).append(' ');
            }
        }
        return affichage.toString();
    }

    public int getTaille() {
        return taille;
    }

    /** Nombre de navires effectivement placés sur la grille. */
    public int getNombreNavires() {
        return nbNavires;
    }

    /** Indique si tous les emplacements de la flotte ont été remplis. */
    public boolean estFlotteComplete() {
        return nbNavires == navires.length;
    }

    public boolean ajouteNavire(Navire navire) {
        if (navire == null || nbNavires >= navires.length) return false;
        if (!estDansGrille(navire.getDebut()) || !estDansGrille(navire.getFin())) return false;
        for (int i = 0; i < nbNavires; i++) {
            if (navire.touche(navires[i])) return false;
        }
        navires[nbNavires++] = navire;
        return true;
    }

    /**
     * Place une flotte sans conserver de placement partiel en cas d'échec.
     */
    public void placementAuto(int[] taillesNavires) {
        verifierTaillesNavires(taillesNavires, taille);
        if (nbNavires + taillesNavires.length > navires.length) {
            throw new IllegalArgumentException("La flotte dépasse la capacité disponible.");
        }

        int nombreInitial = nbNavires;
        Random aleatoire = new Random();
        try {
            for (int longueur : taillesNavires) {
                boolean place = false;
                for (int tentative = 0; tentative < MAX_TENTATIVES_PLACEMENT && !place; tentative++) {
                    place = ajouteNavire(creerNavireAleatoire(longueur, aleatoire));
                }
                if (!place) {
                    throw new IllegalStateException(
                        "Placement impossible après " + MAX_TENTATIVES_PLACEMENT
                        + " tentatives. Réduisez la flotte ou augmentez la grille."
                    );
                }
            }
        } catch (RuntimeException erreur) {
            while (nbNavires > nombreInitial) {
                navires[--nbNavires] = null;
            }
            throw erreur;
        }
    }

    private Navire creerNavireAleatoire(int longueur, Random aleatoire) {
        boolean vertical = aleatoire.nextBoolean();
        int ligne = vertical ? aleatoire.nextInt(taille - longueur + 1) : aleatoire.nextInt(taille);
        int colonne = vertical ? aleatoire.nextInt(taille) : aleatoire.nextInt(taille - longueur + 1);
        return new Navire(new Coordonnee(ligne, colonne), longueur, vertical);
    }

    private boolean estDansGrille(Coordonnee coordonnee) {
        return coordonnee != null && coordonnee.getLigne() < taille && coordonnee.getColonne() < taille;
    }

    private boolean estDansTirsRecus(Coordonnee coordonnee) {
        if (coordonnee == null) return false;
        for (int i = 0; i < nbTirsRecus; i++) {
            if (tirsRecus[i].equals(coordonnee)) return true;
        }
        return false;
    }

    public boolean estTirRecu(Coordonnee coordonnee) {
        return estDansTirsRecus(coordonnee);
    }

    public boolean recoitTir(Coordonnee coordonnee) {
        if (!estDansGrille(coordonnee) || estDansTirsRecus(coordonnee)
                || nbTirsRecus >= tirsRecus.length) return false;

        tirsRecus[nbTirsRecus++] = coordonnee;
        for (int i = 0; i < nbNavires; i++) {
            if (navires[i].contient(coordonnee)) {
                navires[i].recoitTir(coordonnee);
                break;
            }
        }
        return true;
    }

    public boolean estTouche(Coordonnee coordonnee) {
        if (coordonnee == null) return false;
        for (int i = 0; i < nbNavires; i++) {
            if (navires[i].contient(coordonnee) && navires[i].estTouche(coordonnee)) return true;
        }
        return false;
    }

    public boolean estALEau(Coordonnee coordonnee) {
        return estDansTirsRecus(coordonnee) && !estTouche(coordonnee);
    }

    public boolean estCoule(Coordonnee coordonnee) {
        if (coordonnee == null) return false;
        for (int i = 0; i < nbNavires; i++) {
            if (navires[i].contient(coordonnee) && navires[i].estCoule()) return true;
        }
        return false;
    }

    public boolean perdu() {
        if (nbNavires == 0) return false;
        for (int i = 0; i < nbNavires; i++) {
            if (!navires[i].estCoule()) return false;
        }
        return true;
    }
}