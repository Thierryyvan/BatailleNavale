package batailleNavale;

import java.awt.BorderLayout;
import java.awt.GridLayout;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import javax.swing.border.EmptyBorder;

public class FenetreJoueur extends JFrame {

    private static final long serialVersionUID = 1L;

    private final GrilleNavaleGraphique grilleDefense;
    private final GrilleGraphique grilleTirs;

    public FenetreJoueur() {
        this("Nom du joueur", 10, new int[] {1, 2, 3, 4});
    }

    public FenetreJoueur(String nom, int taille) {
        this(nom, taille, new int[] {1, 2, 3, 4});
    }

    public FenetreJoueur(String nom, int taille, int[] navires) {
        if (nom == null || nom.trim().isEmpty()) {
            throw new IllegalArgumentException("Le nom du joueur est obligatoire.");
        }
        if (taille < 3 || taille > 25) {
            throw new IllegalArgumentException("La taille de la grille doit être comprise entre 3 et 25.");
        }
        if (navires == null || navires.length == 0) {
            throw new IllegalArgumentException("La flotte doit contenir au moins un navire.");
        }

        setTitle("Centre naval de " + nom.trim());
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowClosing(java.awt.event.WindowEvent evenement) {
                grilleTirs.annulerSelection();
                dispose();
            }
        });

        grilleTirs = new GrilleGraphique(taille);
        grilleDefense = new GrilleNavaleGraphique(taille, navires.length);
        grilleDefense.placementAuto(navires);

        grilleTirs.setClicActive(true);
        grilleDefense.getGrilleGraphique().setClicActive(false);

        JPanel contenu = new JPanel(new GridLayout(1, 2, 10, 10));
        contenu.setBorder(new EmptyBorder(10, 10, 10, 10));
        setContentPane(contenu);

        JPanel panneauAttaque = new JPanel(new BorderLayout());
        panneauAttaque.add(new JLabel("Grille d'attaque", JLabel.CENTER), BorderLayout.NORTH);
        panneauAttaque.add(grilleTirs, BorderLayout.CENTER);

        JPanel panneauDefense = new JPanel(new BorderLayout());
        panneauDefense.add(new JLabel("Grille de défense", JLabel.CENTER), BorderLayout.NORTH);
        panneauDefense.add(grilleDefense.getGrilleGraphique(), BorderLayout.CENTER);

        contenu.add(panneauAttaque);
        contenu.add(panneauDefense);

        pack();
        setMinimumSize(getSize());
        setLocationByPlatform(true);
    }

    public GrilleGraphique getGrilleTirs() {
        return grilleTirs;
    }

    public GrilleNavaleGraphique getGrilleDefense() {
        return grilleDefense;
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new FenetreJoueur("Test", 10).setVisible(true));
    }
}