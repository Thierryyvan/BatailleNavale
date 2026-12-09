package batailleNavale;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class JoueurAutoNiveau2 extends JoueurAuto {
    private final boolean[][] casesPossibles;
    protected final GrilleNavale grille;
    private final List<Coordonnee> touchesEnCours;
    private final Random random;

    public JoueurAutoNiveau2(GrilleNavale g, String nom) {
        super(g, nom);
        this.grille = g;
        this.casesPossibles = new boolean[g.getTaille()][g.getTaille()];
        this.touchesEnCours = new ArrayList<>();
        this.random = new Random();

        for (int ligne = 0; ligne < casesPossibles.length; ligne++) {
            for (int colonne = 0; colonne < casesPossibles.length; colonne++) {
                casesPossibles[ligne][colonne] = true;
            }
        }
    }

    public JoueurAutoNiveau2(GrilleNavale g) {
        this(g, "NomJoueur");
    }

    @Override
    public Coordonnee choixAttaque() {
        List<Coordonnee> candidates = new ArrayList<>();

        // Priorité aux cases voisines des navires déjà touchés mais pas encore coulés.
        for (Coordonnee touche : touchesEnCours) {
            ajouterSiDisponible(candidates, touche.getLigne() - 1, touche.getColonne());
            ajouterSiDisponible(candidates, touche.getLigne() + 1, touche.getColonne());
            ajouterSiDisponible(candidates, touche.getLigne(), touche.getColonne() - 1);
            ajouterSiDisponible(candidates, touche.getLigne(), touche.getColonne() + 1);
        }

        // Si aucune cible voisine n'est disponible, choisir parmi toutes les cases restantes.
        if (candidates.isEmpty()) {
            for (int ligne = 0; ligne < casesPossibles.length; ligne++) {
                for (int colonne = 0; colonne < casesPossibles.length; colonne++) {
                    if (casesPossibles[ligne][colonne]) {
                        candidates.add(new Coordonnee(ligne, colonne));
                    }
                }
            }
        }

        if (candidates.isEmpty()) {
            throw new IllegalStateException("Toutes les cases de la grille ont déjà été ciblées.");
        }

        Coordonnee choix = candidates.get(random.nextInt(candidates.size()));
        casesPossibles[choix.getLigne()][choix.getColonne()] = false;
        return choix;
    }

    private void ajouterSiDisponible(List<Coordonnee> candidates, int ligne, int colonne) {
        if (ligne >= 0 && ligne < casesPossibles.length
                && colonne >= 0 && colonne < casesPossibles.length
                && casesPossibles[ligne][colonne]) {
            Coordonnee candidate = new Coordonnee(ligne, colonne);
            if (!candidates.contains(candidate)) {
                candidates.add(candidate);
            }
        }
    }

    @Override
    protected void retourAttaque(Coordonnee c, int etat) {
        switch (etat) {
            case Joueur.TOUCHE:
                ajouterToucheEnCours(c);
                System.out.println("Attaque en " + c + " : vous avez touché un navire.");
                break;
            case Joueur.COULE:
                ajouterToucheEnCours(c);
                marquerNavireCoule(c);
                System.out.println("Attaque en " + c + " : vous avez coulé un navire.");
                break;
            case Joueur.A_L_EAU:
                System.out.println("Attaque en " + c + " : à l'eau.");
                break;
            case Joueur.GAMEOVER:
                System.out.println("Attaque en " + c + " : GAME OVER, vous avez gagné.");
                break;
            default:
                System.out.println("État d'attaque inconnu.");
                break;
        }
    }

    private void ajouterToucheEnCours(Coordonnee c) {
        if (!touchesEnCours.contains(c)) {
            touchesEnCours.add(c);
        }
    }

    private void marquerNavireCoule(Coordonnee derniereCase) {
        // Les navires ne peuvent pas être adjacents : les cases touchées
        // connectées orthogonalement appartiennent donc au même navire.
        List<Coordonnee> navireCoule = new ArrayList<>();
        List<Coordonnee> aExplorer = new ArrayList<>();
        aExplorer.add(derniereCase);

        while (!aExplorer.isEmpty()) {
            Coordonnee actuelle = aExplorer.remove(aExplorer.size() - 1);
            if (navireCoule.contains(actuelle)) {
                continue;
            }

            navireCoule.add(actuelle);
            for (Coordonnee touche : touchesEnCours) {
                if (!navireCoule.contains(touche) && actuelle.voisine(touche)) {
                    aExplorer.add(touche);
                }
            }
        }

        // Après avoir coulé le navire, aucune case autour de ses segments
        // ne peut contenir un autre navire (règle de placement du jeu).
        for (Coordonnee segment : navireCoule) {
            int ligne = segment.getLigne();
            int colonne = segment.getColonne();
            desactiverCase(ligne - 1, colonne);
            desactiverCase(ligne + 1, colonne);
            desactiverCase(ligne, colonne - 1);
            desactiverCase(ligne, colonne + 1);
        }

        touchesEnCours.removeAll(navireCoule);
    }

    private void desactiverCase(int ligne, int colonne) {
        if (ligne >= 0 && ligne < casesPossibles.length
                && colonne >= 0 && colonne < casesPossibles.length) {
            casesPossibles[ligne][colonne] = false;
        }
    }

    @Override
    protected void retourDefense(Coordonnee c, int etat) {
        switch (etat) {
            case Joueur.TOUCHE:
                System.out.println("Votre navire a été touché en " + c + ".");
                break;
            case Joueur.COULE:
                System.out.println("Votre navire a été coulé en " + c + ".");
                break;
            case Joueur.A_L_EAU:
                System.out.println("L'adversaire a tiré à l'eau en " + c + ".");
                break;
            case Joueur.GAMEOVER:
                System.out.println("C'est fini, vous avez perdu.");
                break;
            default:
                System.out.println("État de défense inconnu.");
                break;
        }
    }
}