package batailleNavale;

import java.awt.Color;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;

public class JoueurGraphique extends JoueurAvecGrille {

    private final GrilleGraphique grilleTirs;

    public JoueurGraphique(GrilleNavaleGraphique grilleDefense, GrilleGraphique grilleTirs, String nom) {
        super(verifierGrille(grilleDefense), nom);
        this.grilleTirs = verifierGrilleTirs(grilleTirs);
    }

    public JoueurGraphique(GrilleNavaleGraphique grilleDefense, GrilleGraphique grilleTirs) {
        super(verifierGrille(grilleDefense));
        this.grilleTirs = verifierGrilleTirs(grilleTirs);
    }

    private static GrilleNavaleGraphique verifierGrille(GrilleNavaleGraphique grille) {
        if (grille == null) throw new IllegalArgumentException("La grille de défense est obligatoire.");
        return grille;
    }

    private static GrilleGraphique verifierGrilleTirs(GrilleGraphique grille) {
        if (grille == null) throw new IllegalArgumentException("La grille de tirs est obligatoire.");
        return grille;
    }

    @Override
    public Coordonnee choixAttaque() {
        return grilleTirs.getCoordonneeSelectionnee();
    }

    private void afficherMessage(String message) {
        SwingUtilities.invokeLater(() ->
            JOptionPane.showMessageDialog(grilleTirs, message, "Bataille navale", JOptionPane.INFORMATION_MESSAGE)
        );
    }

    @Override
    protected void retourAttaque(Coordonnee coordonnee, int etat) {
        if (coordonnee == null) return;

        Color couleur = etat == A_L_EAU ? Color.BLUE : Color.RED;
        grilleTirs.colorie(coordonnee, couleur);

        switch (etat) {
            case TOUCHE:
                afficherMessage("Vous avez touché un navire en " + coordonnee + ".");
                break;
            case COULE:
                afficherMessage("Vous avez coulé un navire en " + coordonnee + " !");
                break;
            case GAMEOVER:
                afficherMessage("Vous avez gagné !");
                break;
            default:
                break;
        }
    }

    @Override
    protected void retourDefense(Coordonnee coordonnee, int etat) {
        switch (etat) {
            case TOUCHE:
                afficherMessage("L'adversaire vous a touché en " + coordonnee + ".");
                break;
            case COULE:
                afficherMessage("L'adversaire a coulé un de vos navires en " + coordonnee + " !");
                break;
            case GAMEOVER:
                afficherMessage("La partie est terminée : vous avez perdu.");
                break;
            default:
                break;
        }
    }
}