package batailleNavale;

public class JoueurAutoNiveau1 extends JoueurAuto {
    private Coordonnee[] coordonneeTouche;
    private int tir;

    public JoueurAutoNiveau1(GrilleNavale g, String nom) {
        super(g, nom);
        initialiserHistorique(g);
    }

    public JoueurAutoNiveau1(GrilleNavale g) {
        super(g);
        initialiserHistorique(g);
    }

    private void initialiserHistorique(GrilleNavale g) {
        int taille = g.getTaille();
        this.coordonneeTouche = new Coordonnee[taille * taille];
        this.tir = 0;
    }

    @Override
    public Coordonnee choixAttaque() {
        int taille = super.getTailleGrille();
        int nombreCases = taille * taille;

        // Toutes les cases ont déjà été ciblées : éviter une boucle infinie.
        if (tir >= nombreCases) {
            throw new IllegalStateException("Toutes les cases de la grille ont déjà été ciblées.");
        }

        // Choisir un point de départ aléatoire, puis parcourir la grille
        // jusqu'à trouver une case qui n'a pas encore été ciblée.
        int depart = (int) (Math.random() * nombreCases);

        for (int decalage = 0; decalage < nombreCases; decalage++) {
            int index = (depart + decalage) % nombreCases;
            int ligne = index / taille;
            int colonne = index % taille;
            Coordonnee candidate = new Coordonnee(ligne, colonne);

            if (!estDejaCiblee(candidate)) {
                coordonneeTouche[tir] = candidate;
                tir++;
                return candidate;
            }
        }

        // Garde-fou : normalement inaccessible grâce au compteur tir.
        throw new IllegalStateException("Aucune case disponible pour une nouvelle attaque.");
    }

    private boolean estDejaCiblee(Coordonnee coordonnee) {
        for (int i = 0; i < tir; i++) {
            if (coordonneeTouche[i].equals(coordonnee)) {
                return true;
            }
        }
        return false;
    }

    @Override
    protected void retourAttaque(Coordonnee c, int etat) {
        switch (etat) {
            case TOUCHE:
                System.out.println("Attaque en " + c + " : touché.");
                break;
            case COULE:
                System.out.println("Attaque en " + c + " : coulé.");
                break;
            case A_L_EAU:
                System.out.println("Attaque en " + c + " : à l'eau.");
                break;
            case GAMEOVER:
                System.out.println("Attaque en " + c + " : GAME OVER, vous avez gagné.");
                break;
            default:
                System.out.println("État inconnu.");
                break;
        }
    }

    @Override
    protected void retourDefense(Coordonnee c, int etat) {
        switch (etat) {
            case TOUCHE:
                System.out.println("L'adversaire m'a touché en " + c + " !");
                break;
            case COULE:
                System.out.println("L'adversaire a coulé un de mes navires en " + c + " !");
                break;
            case A_L_EAU:
                System.out.println("Plouf (à l'eau).");
                break;
            case GAMEOVER:
                System.out.println("C'est fini, j'ai perdu.");
                break;
            default:
                System.out.println("État inconnu.");
                break;
        }
    }
}