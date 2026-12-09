package batailleNavale;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.RenderingHints;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;

import javax.imageio.ImageIO;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;

class JButtonCoordonnee extends JButton {
    private static final long serialVersionUID = 1L;
    private final Coordonnee coordonnee;

    JButtonCoordonnee(Coordonnee coordonnee) {
        this.coordonnee = coordonnee;
        setFocusable(false);
    }

    Coordonnee getCoordonnee() {
        return coordonnee;
    }
}

/** Grille Swing composée de boutons représentant les coordonnées. */
public class GrilleGraphique extends JPanel implements ActionListener {

    private static final long serialVersionUID = 8857166149660579225L;
    private static final int TAILLE_CASE = 40;

    private final JButtonCoordonnee[][] cases;
    private final boolean[][] casesSelectionnees;
    private final int taille;
    private Coordonnee coordonneeSelectionnee;
    private boolean selectionAnnulee;
    private final Map<String, ImageIcon> icones = new HashMap<>();

    public GrilleGraphique(int taille) {
        if (taille < 2 || taille > 26) {
            throw new IllegalArgumentException("La taille de la grille doit être comprise entre 2 et 26.");
        }
        this.taille = taille;
        this.cases = new JButtonCoordonnee[taille][taille];
        this.casesSelectionnees = new boolean[taille][taille];
        setLayout(new GridLayout(taille + 1, taille + 1));

        add(new JLabel());
        for (int colonne = 0; colonne < taille; colonne++) {
            JLabel etiquette = new JLabel(String.valueOf((char) ('A' + colonne)), SwingConstants.CENTER);
            add(etiquette);
        }

        for (int ligne = 0; ligne < taille; ligne++) {
            add(new JLabel(String.valueOf(ligne + 1), SwingConstants.CENTER));
            for (int colonne = 0; colonne < taille; colonne++) {
                JButtonCoordonnee bouton = new JButtonCoordonnee(new Coordonnee(ligne, colonne));
                bouton.setPreferredSize(new Dimension(TAILLE_CASE, TAILLE_CASE));
                bouton.addActionListener(this);
                cases[ligne][colonne] = bouton;
                add(bouton);
            }
        }
        setClicActive(false);
    }

    public int getTaille() {
        return taille;
    }

    private boolean estValide(Coordonnee c) {
        return c != null && c.getLigne() >= 0 && c.getLigne() < taille
            && c.getColonne() >= 0 && c.getColonne() < taille;
    }

    private void appliquer(Runnable action) {
        if (SwingUtilities.isEventDispatchThread()) action.run();
        else SwingUtilities.invokeLater(action);
    }

    public void colorie(Coordonnee coordonnee, Color couleur) {
        if (!estValide(coordonnee) || couleur == null) {
            throw new IllegalArgumentException("Coordonnée ou couleur invalide.");
        }
        appliquer(() -> cases[coordonnee.getLigne()][coordonnee.getColonne()].setBackground(couleur));
    }

    public void colorie(Coordonnee debut, Coordonnee fin, Color couleur) {
        if (!estValide(debut) || !estValide(fin) || couleur == null
                || debut.getLigne() > fin.getLigne() || debut.getColonne() > fin.getColonne()) {
            throw new IllegalArgumentException("Zone ou couleur invalide.");
        }
        appliquer(() -> {
            for (int ligne = debut.getLigne(); ligne <= fin.getLigne(); ligne++) {
                for (int colonne = debut.getColonne(); colonne <= fin.getColonne(); colonne++) {
                    cases[ligne][colonne].setBackground(couleur);
                }
            }
        });
    }

    private ImageIcon chargerIcone(String fichier) {
        if (icones.containsKey(fichier)) return icones.get(fichier);
        String chemin = "/" + getClass().getPackage().getName().replace('.', '/') + "/" + fichier;
        try (InputStream flux = getClass().getResourceAsStream(chemin)) {
            if (flux == null) throw new IllegalStateException("Ressource graphique introuvable : " + fichier);
            BufferedImage image = ImageIO.read(flux);
            if (image == null) throw new IllegalStateException("Format d'image invalide : " + fichier);
            ImageIcon icone = new ImageIcon(resize(image, TAILLE_CASE, TAILLE_CASE));
            icones.put(fichier, icone);
            return icone;
        } catch (IOException e) {
            throw new IllegalStateException("Impossible de charger l'image : " + fichier, e);
        }
    }

    public void setImage(Coordonnee coordonnee, boolean touche) {
        if (!estValide(coordonnee)) throw new IllegalArgumentException("Coordonnée hors grille.");
        ImageIcon icone = chargerIcone(touche ? "feu.png" : "eau.png");
        appliquer(() -> {
            JButton bouton = cases[coordonnee.getLigne()][coordonnee.getColonne()];
            bouton.setIcon(icone);
            bouton.setDisabledIcon(icone);
        });
    }

    public void setImageNavireVertical(Coordonnee debut, Coordonnee fin) {
        definirImageNavire(debut, fin, true);
    }

    public void setImageNavireHorizontal(Coordonnee debut, Coordonnee fin) {
        definirImageNavire(debut, fin, false);
    }

    private void definirImageNavire(Coordonnee debut, Coordonnee fin, boolean vertical) {
        if (!estValide(debut) || !estValide(fin)) {
            throw new IllegalArgumentException("Coordonnées du navire hors grille.");
        }
        if ((vertical && (debut.getColonne() != fin.getColonne() || debut.getLigne() > fin.getLigne()))
                || (!vertical && (debut.getLigne() != fin.getLigne() || debut.getColonne() > fin.getColonne()))) {
            throw new IllegalArgumentException("Les coordonnées ne décrivent pas un navire aligné.");
        }

        ImageIcon milieu = chargerIcone("navire.png");
        ImageIcon premiere = chargerIcone(vertical ? "hautNavire.png" : "gaucheNavire.png");
        ImageIcon derniere = chargerIcone(vertical ? "basNavire.png" : "droiteNavire.png");
        appliquer(() -> {
            int longueur = vertical ? fin.getLigne() - debut.getLigne() + 1
                                    : fin.getColonne() - debut.getColonne() + 1;
            for (int i = 0; i < longueur; i++) {
                int ligne = debut.getLigne() + (vertical ? i : 0);
                int colonne = debut.getColonne() + (vertical ? 0 : i);
                ImageIcon icone = i == 0 ? premiere : (i == longueur - 1 ? derniere : milieu);
                JButton bouton = cases[ligne][colonne];
                bouton.setIcon(icone);
                bouton.setDisabledIcon(icone);
            }
        });
    }

    public static BufferedImage resize(BufferedImage image, int largeur, int hauteur) {
        if (image == null || largeur <= 0 || hauteur <= 0) {
            throw new IllegalArgumentException("Image ou dimensions invalides.");
        }
        BufferedImage resultat = new BufferedImage(largeur, hauteur, BufferedImage.TYPE_INT_ARGB);
        Graphics2D graphics = resultat.createGraphics();
        try {
            graphics.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
            graphics.drawImage(image, 0, 0, largeur, hauteur, null);
        } finally {
            graphics.dispose();
        }
        return resultat;
    }

    @Override
    public Dimension getPreferredSize() {
        Dimension dimension = super.getPreferredSize();
        int cote = Math.max(dimension.width, dimension.height);
        return new Dimension(cote, cote);
    }

    public void setClicActive(boolean active) {
        appliquer(() -> {
            for (int ligne = 0; ligne < taille; ligne++) {
                for (int colonne = 0; colonne < taille; colonne++) {
                    cases[ligne][colonne].setEnabled(active && !casesSelectionnees[ligne][colonne]);
                }
            }
        });
    }

    /**
     * Annule une sélection en attente, notamment lorsque la fenêtre est fermée.
     * Réveille le thread de jeu afin qu'il puisse terminer proprement.
     */
    public synchronized void annulerSelection() {
        selectionAnnulee = true;
        coordonneeSelectionnee = null;
        notifyAll();
    }

    @Override
    public void actionPerformed(ActionEvent evenement) {
        if (!(evenement.getSource() instanceof JButtonCoordonnee)) return;
        JButtonCoordonnee bouton = (JButtonCoordonnee) evenement.getSource();
        synchronized (this) {
            if (coordonneeSelectionnee != null || !bouton.isEnabled()) return;
            coordonneeSelectionnee = bouton.getCoordonnee();
            casesSelectionnees[coordonneeSelectionnee.getLigne()][coordonneeSelectionnee.getColonne()] = true;
            setClicActive(false);
            notifyAll();
        }
    }

    /** Attend une sélection sans perdre de notification ni bloquer le thread Swing. */
    public synchronized Coordonnee getCoordonneeSelectionnee() {
        if (SwingUtilities.isEventDispatchThread()) {
            throw new IllegalStateException("La sélection doit être attendue depuis un thread de jeu, pas l'EDT Swing.");
        }
        if (selectionAnnulee) throw new IllegalStateException("La fenêtre de jeu a été fermée.");
        coordonneeSelectionnee = null;
        setClicActive(true);
        while (coordonneeSelectionnee == null && !selectionAnnulee) {
            try {
                wait();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                throw new IllegalStateException("Attente de sélection interrompue.", e);
            }
        }
        if (selectionAnnulee) {
            throw new IllegalStateException("La fenêtre de jeu a été fermée.");
        }
        Coordonnee selection = coordonneeSelectionnee;
        coordonneeSelectionnee = null;
        return selection;
    }
}