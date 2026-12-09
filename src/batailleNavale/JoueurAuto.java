package batailleNavale;

import java.util.Random;

public class JoueurAuto extends JoueurAvecGrille {

    private final boolean[][] casesCiblees;
    private final Random random;

    public JoueurAuto(GrilleNavale g, String nom) {
        super(g, nom);
        this.casesCiblees = new boolean[g.getTaille()][g.getTaille()];
        this.random = new Random();
    }

    public JoueurAuto(GrilleNavale g) {
        this(g, "Joueur automatique");
    }

    @Override
    protected void retourAttaque(Coordonnee c, int etat) {
        String resultat;

        switch (etat) {
            case TOUCHE:
                resultat = "Vous avez touché un navire.";
                break;
            case COULE:
                resultat = "Vous avez coulé un navire.";
                break;
            case A_L_EAU:
                resultat = "À l'eau.";
                break;
            case GAMEOVER:
                resultat = "Vous avez gagné !";
                break;
            default:
                resultat = "Résultat inconnu.";
                break;
        }

        System.out.println("Attaque en " + c + " : " + resultat);
    }

    @Override
    protected void retourDefense(Coordonnee c, int etat) {
        String resultat;

        switch (etat) {
            case TOUCHE:
                resultat = "Votre navire a été touché.";
                break;
            case COULE:
                resultat = "Votre navire a été coulé.";
                break;
            case A_L_EAU:
                resultat = "L'adversaire a tiré à l'eau.";
                break;
            case GAMEOVER:
                resultat = "Vous avez perdu.";
                break;
            default:
                resultat = "Résultat inconnu.";
                break;
        }

        System.out.println("Attaque ennemie en " + c + " : " + resultat);
    }

    @Override
    public Coordonnee choixAttaque() {
        int taille = getTailleGrille();
        int nombreCases = taille * taille;
        int depart = random.nextInt(nombreCases);

        // Parcours borné de toute la grille à partir d'une position aléatoire.
        for (int decalage = 0; decalage < nombreCases; decalage++) {
            int index = (depart + decalage) % nombreCases;
            int ligne = index / taille;
            int colonne = index % taille;

            if (!casesCiblees[ligne][colonne]) {
                casesCiblees[ligne][colonne] = true;
                return new Coordonnee(ligne, colonne);
            }
        }

        throw new IllegalStateException(
            "Toutes les cases de la grille adverse ont déjà été ciblées."
        );
    }
}