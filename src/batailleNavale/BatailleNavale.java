package batailleNavale;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.EventQueue;
import java.awt.FlowLayout;
import java.awt.Font;
import java.util.Arrays;

import javax.swing.BoxLayout;
import javax.swing.ButtonGroup;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JRadioButton;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.border.EmptyBorder;
import javax.swing.border.TitledBorder;

public class BatailleNavale {

    protected static final Color BG_COLOR = new Color(245, 246, 251);
    protected static final Color PANEL_COLOR = new Color(211, 217, 234);
    protected static final Color BUTTON_COLOR = new Color(41, 79, 107);
    protected static final Color BUTTON_TEXT_COLOR = Color.WHITE;
    protected static final Color ERROR_COLOR = Color.RED;

    protected static final Font LABEL_FONT = new Font("SansSerif", Font.PLAIN, 12);
    protected static final Font PANEL_FONT = new Font("SansSerif", Font.BOLD, 12);
    protected static final Font BUTTON_FONT = new Font("SansSerif", Font.BOLD, 13);

    private JFrame frame;
    private JTextField textTailleGrille;
    private JTextField textNomJ1;
    private JTextField textNomJ2;
    private JLabel lblErreur;
    private JButton btnLancer;

    private JRadioButton rdbtnJ1Graphique, rdbtnJ1Texte, rdbtnJ1Auto, rdbtnIamoyen;
    private JRadioButton rdbtnJ2Graphique, rdbtnJ2Texte, rdbtnJ2Auto, rdbtnIamoyen2;
    private final ButtonGroup groupeJ1 = new ButtonGroup();
    private final ButtonGroup groupeJ2 = new ButtonGroup();

    public static void main(String[] args) {
        EventQueue.invokeLater(() -> new BatailleNavale().frame.setVisible(true));
    }

    public BatailleNavale() {
        initialize();
    }

    private void initialize() {
        frame = new JFrame("Bataille Navale");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setContentPane(creerInterface());
        frame.setSize(360, 500);
        frame.setLocationRelativeTo(null);
    }

    private JPanel creerInterface() {
        JPanel principal = new JPanel();
        principal.setBackground(BG_COLOR);
        principal.setBorder(new EmptyBorder(10, 10, 10, 10));
        principal.setLayout(new BoxLayout(principal, BoxLayout.Y_AXIS));

        JPanel panneauTaille = new JPanel(new FlowLayout(FlowLayout.LEFT));
        panneauTaille.setBackground(BG_COLOR);
        panneauTaille.add(new JLabel("Taille de la grille :"));
        textTailleGrille = new JTextField("10", 5);
        panneauTaille.add(textTailleGrille);
        principal.add(panneauTaille);

        JPanel panneauJ1 = creerPanneauJoueur("Joueur 1", true);
        JPanel panneauJ2 = creerPanneauJoueur("Joueur 2", false);
        principal.add(panneauJ1);
        principal.add(panneauJ2);

        JPanel panneauBas = new JPanel(new FlowLayout(FlowLayout.CENTER));
        panneauBas.setBackground(BG_COLOR);
        lblErreur = new JLabel(" ");
        lblErreur.setForeground(ERROR_COLOR);
        panneauBas.add(lblErreur);

        btnLancer = new JButton("Lancer la partie");
        btnLancer.setFont(BUTTON_FONT);
        btnLancer.setBackground(BUTTON_COLOR);
        btnLancer.setForeground(BUTTON_TEXT_COLOR);
        btnLancer.addActionListener(e -> demarrerPartie());
        panneauBas.add(btnLancer);
        principal.add(panneauBas);
        return principal;
    }

    private JPanel creerPanneauJoueur(String titre, boolean premier) {
        JPanel panneau = new JPanel();
        panneau.setBorder(new TitledBorder(null, titre, TitledBorder.LEFT, TitledBorder.TOP, PANEL_FONT));
        panneau.setLayout(new BoxLayout(panneau, BoxLayout.Y_AXIS));
        panneau.setBackground(BG_COLOR);

        JPanel ligneNom = new JPanel(new FlowLayout(FlowLayout.LEFT));
        ligneNom.setBackground(BG_COLOR);
        ligneNom.add(new JLabel("Nom :"));
        JTextField champNom = new JTextField(premier ? "Samir" : "Louis", 12);
        ligneNom.add(champNom);
        panneau.add(ligneNom);

        JRadioButton graphique = new JRadioButton("Joueur graphique", premier);
        JRadioButton texte = new JRadioButton("Joueur texte");
        JRadioButton facile = new JRadioButton("IA (Facile)", !premier);
        JRadioButton moyen = new JRadioButton("IA (Moyen)");

        ButtonGroup groupe = premier ? groupeJ1 : groupeJ2;
        groupe.add(graphique);
        groupe.add(texte);
        groupe.add(facile);
        groupe.add(moyen);

        panneau.add(graphique);
        panneau.add(texte);
        panneau.add(facile);
        panneau.add(moyen);

        if (premier) {
            textNomJ1 = champNom;
            rdbtnJ1Graphique = graphique;
            rdbtnJ1Texte = texte;
            rdbtnJ1Auto = facile;
            rdbtnIamoyen = moyen;
        } else {
            textNomJ2 = champNom;
            rdbtnJ2Graphique = graphique;
            rdbtnJ2Texte = texte;
            rdbtnJ2Auto = facile;
            rdbtnIamoyen2 = moyen;
        }
        return panneau;
    }

    private void demarrerPartie() {
        if (!SwingUtilities.isEventDispatchThread()) {
            SwingUtilities.invokeLater(this::demarrerPartie);
            return;
        }

        final int taille;
        try {
            taille = Integer.parseInt(textTailleGrille.getText().trim());
            if (taille < 3 || taille > 25) {
                afficherErreur("La taille de la grille doit être comprise entre 3 et 25.");
                return;
            }
        } catch (NumberFormatException e) {
            afficherErreur("Entrez un nombre valide pour la taille de la grille.");
            return;
        }

        String nomJ1 = nomOuDefaut(textNomJ1.getText(), "Joueur 1");
        String nomJ2 = nomOuDefaut(textNomJ2.getText(), "Joueur 2");
        if (nomJ1.equalsIgnoreCase(nomJ2)) {
            afficherErreur("Les deux joueurs doivent avoir des noms différents.");
            return;
        }

        btnLancer.setEnabled(false);
        lblErreur.setText("Préparation de la partie...");

        try {
            int[] flotte = genererTableauNavires(taille);
            Joueur joueur1 = creerJoueur(1, nomJ1, taille, flotte);
            Joueur joueur2 = creerJoueur(2, nomJ2, taille, flotte);

            Thread partie = new Thread(() -> {
                try {
                    joueur1.jouerAvec(joueur2);
                } catch (RuntimeException erreur) {
                    SwingUtilities.invokeLater(() -> afficherErreur(
                        "La partie s'est arrêtée : " + erreur.getMessage()
                    ));
                } finally {
                    SwingUtilities.invokeLater(() -> {
                        btnLancer.setEnabled(true);
                        if ("Préparation de la partie...".equals(lblErreur.getText())) {
                            lblErreur.setText(" ");
                        }
                    });
                }
            }, "bataille-navale-partie");
            partie.setUncaughtExceptionHandler((thread, erreur) ->
                SwingUtilities.invokeLater(() -> afficherErreur("Erreur inattendue : " + erreur.getMessage()))
            );
            partie.start();
            lblErreur.setText("Partie en cours...");
        } catch (RuntimeException erreur) {
            btnLancer.setEnabled(true);
            afficherErreur("Impossible de créer la partie : " + erreur.getMessage());
        }
    }

    private Joueur creerJoueur(int numero, String nom, int taille, int[] flotte) {
        if (numero == 1 && rdbtnJ1Graphique.isSelected()
                || numero == 2 && rdbtnJ2Graphique.isSelected()) {
            FenetreJoueur fenetre = new FenetreJoueur(nom, taille, flotte);
            Joueur joueur = new JoueurGraphique(fenetre.getGrilleDefense(), fenetre.getGrilleTirs(), nom);
            fenetre.setVisible(true);
            return joueur;
        }
        if (numero == 1 && rdbtnJ1Texte.isSelected()
                || numero == 2 && rdbtnJ2Texte.isSelected()) {
            return new JoueurTexte(new GrilleNavale(taille, flotte), nom);
        }
        if (numero == 1 && rdbtnJ1Auto.isSelected()
                || numero == 2 && rdbtnJ2Auto.isSelected()) {
            return new JoueurAuto(new GrilleNavale(taille, flotte), nom);
        }
        return new JoueurAutoNiveau2(new GrilleNavale(taille, flotte), nom);
    }

    private static String nomOuDefaut(String nom, String defaut) {
        return nom == null || nom.trim().isEmpty() ? defaut : nom.trim();
    }

    private void afficherErreur(String message) {
        lblErreur.setText(message);
    }

    private int[] genererTableauNavires(int taille) {
        int nombreNavires = Math.max(1, taille / 2);
        int[] flotte = new int[nombreNavires];
        for (int i = 0; i < nombreNavires; i++) {
            flotte[i] = Math.min(i + 1, 5);
        }
        return Arrays.copyOf(flotte, flotte.length);
    }
}