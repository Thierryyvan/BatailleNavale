package batailleNavale;

/**
 * @author Thierry
 * @author Irvin
 * @author Samir
 * @author Louis
 * @author Ziang
 * @author Aleksei
 */
public class GrilleNavale {
    private static final int MAX_TENTATIVES_PLACEMENT = 10000;

    private Navire[] navires;
    private int nbNavires;
    private int taille;
    private Coordonnee[] tirsRecus;
    private int nbTirsRecus;

    public GrilleNavale(int taille, int[] taillesNavires) {
        verifierTailleGrille(taille);
        verifierTaillesNavires(taillesNavires, taille);

        this.taille = taille;
        this.nbNavires = 0;
        this.navires = new Navire[taillesNavires.length];
        this.nbTirsRecus = 0;
        this.tirsRecus = new Coordonnee[taille * taille];

        placementAuto(taillesNavires);
    }

    public GrilleNavale(int taille, int nbNavires) {
        verifierTailleGrille(taille);
        if (nbNavires <= 0) {
            throw new IllegalArgumentException("Il faut au moins un navire pour jouer");
        }

        this.taille = taille;
        this.nbNavires = 0;
        this.navires = new Navire[nbNavires];
        this.nbTirsRecus = 0;
        this.tirsRecus = new Coordonnee[taille * taille];
    }

    private static void verifierTailleGrille(int taille) {
        if (taille < 2 || taille > 26) {
            throw new IllegalArgumentException("La taille de la grille doit être comprise entre 2 et 26");
        }
    }

    private static void verifierTaillesNavires(int[] taillesNavires, int tailleGrille) {
        if (taillesNavires == null || taillesNavires.length == 0) {
            throw new IllegalArgumentException("La flotte doit contenir au moins un navire");
        }

        for (int tailleNavire : taillesNavires) {
            if (tailleNavire < 1 || tailleNavire > tailleGrille) {
                throw new IllegalArgumentException(
                    "Chaque navire doit avoir une taille comprise entre 1 et " + tailleGrille
                );
            }
        }
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();

        sb.append("  ");
        for (int i = 0; i < taille; i++) {
            sb.append(" ").append((char) ('A' + i)).append(" ");
        }

        for (int i = 0; i < taille; i++) {
            sb.append("\n");
            if (i < 9) sb.append(" ");
            sb.append(i + 1);

            for (int j = 0; j < taille; j++) {
                Coordonnee c = new Coordonnee(i, j);
                boolean tirRecu = estDansTirsRecus(c);
                boolean occupe = false;
                boolean touche = false;

                for (int n = 0; n < nbNavires; n++) {
                    if (navires[n].contient(c)) {
                        occupe = true;
                        touche = navires[n].estTouche(c);
                        break;
                    }
                }

                char symbole = '.';
                if (tirRecu) {
                    symbole = touche ? 'X' : 'O';
                } else if (occupe) {
                    symbole = '#';
                }
                sb.append(" ").append(symbole).append(" ");
            }
        }
        return sb.toString();
    }

    public int getTaille() {
        return taille;
    }

    public boolean ajouteNavire(Navire n) {
        if (n == null || nbNavires >= navires.length) {
            return false;
        }

        if (!estDansGrille(n.getDebut()) || !estDansGrille(n.getFin())) {
            return false;
        }

        for (int i = 0; i < nbNavires; i++) {
            if (n.touche(navires[i]) || n.chevauche(navires[i])) {
                return false;
            }
        }

        navires[nbNavires] = n;
        nbNavires++;
        return true;
    }

    public void placementAuto(int[] taillesNavires) {
        verifierTaillesNavires(taillesNavires, taille);

        if (nbNavires + taillesNavires.length > navires.length) {
            throw new IllegalArgumentException("La flotte dépasse le nombre d'emplacements disponibles");
        }

        java.util.Random rand = new java.util.Random();

        for (int tailleNavire : taillesNavires) {
            boolean place = false;
            int tentatives = 0;

            while (!place && tentatives < MAX_TENTATIVES_PLACEMENT) {
                Navire n = randomNavire(tailleNavire, rand);
                place = ajouteNavire(n);
                tentatives++;
            }

            if (!place) {
                throw new IllegalStateException(
                    "Placement impossible après " + MAX_TENTATIVES_PLACEMENT
                    + " tentatives. Vérifiez la taille de la grille et la composition de la flotte."
                );
            }
        }
    }

    private Navire randomNavire(int tailleNavire, java.util.Random rand) {
        boolean estVertical = rand.nextBoolean();
        int ligne;
        int colonne;

        if (estVertical) {
            ligne = rand.nextInt(taille - tailleNavire + 1);
            colonne = rand.nextInt(taille);
        } else {
            ligne = rand.nextInt(taille);
            colonne = rand.nextInt(taille - tailleNavire + 1);
        }

        return new Navire(new Coordonnee(ligne, colonne), tailleNavire, estVertical);
    }

    private boolean estDansGrille(Coordonnee c) {
        return c != null
            && c.getLigne() >= 0 && c.getLigne() < taille
            && c.getColonne() >= 0 && c.getColonne() < taille;
    }

    private boolean estDansTirsRecus(Coordonnee c) {
        for (int i = 0; i < nbTirsRecus; i++) {
            if (tirsRecus[i].equals(c)) return true;
        }
        return false;
    }

    private boolean ajouteDansTirsRecus(Coordonnee c) {
        if (!estDansGrille(c) || estDansTirsRecus(c)) return false;
        if (nbTirsRecus >= tirsRecus.length) return false;

        tirsRecus[nbTirsRecus] = c;
        nbTirsRecus++;
        return true;
    }

    public boolean recoitTir(Coordonnee c) {
        if (!ajouteDansTirsRecus(c)) return false;

        for (int i = 0; i < nbNavires; i++) {
            if (navires[i].contient(c)) {
                navires[i].recoitTir(c);
                break;
            }
        }

        return true;
    }

    public boolean estTouche(Coordonnee c) {
        for (int i = 0; i < nbNavires; i++) {
            if (navires[i].contient(c) && navires[i].estTouche(c)) {
                return true;
            }
        }
        return false;
    }

    public boolean estALEau(Coordonnee c) {
        return estDansTirsRecus(c) && !estTouche(c);
    }

    public boolean estCoule(Coordonnee c) {
        for (int i = 0; i < nbNavires; i++) {
            if (navires[i].contient(c) && navires[i].estCoule()) {
                return true;
            }
        }
        return false;
    }

    public boolean perdu() {
        for (int i = 0; i < nbNavires; i++) {
            if (!navires[i].estCoule()) return false;
        }
        return true;
    }
}