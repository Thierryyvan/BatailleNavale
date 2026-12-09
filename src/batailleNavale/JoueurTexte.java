package batailleNavale;

import java.util.Scanner;

public class JoueurTexte extends JoueurAvecGrille {

    // Un scanner partagé évite que plusieurs Scanner lisent simultanément System.in.
    private static final Scanner SCANNER = new Scanner(System.in);

    public JoueurTexte(GrilleNavale g, String nom) {
        super(g, nom);
    }

    public JoueurTexte(GrilleNavale g) {
        super(g);
    }

    @Override
    protected void retourAttaque(Coordonnee c, int etat) {
        System.out.print("Vous attaquez en " + c + " : ");
        switch (etat) {
            case TOUCHE:
                System.out.println("touché !");
                break;
            case COULE:
                System.out.println("coulé !");
                break;
            case A_L_EAU:
                System.out.println("à l'eau.");
                break;
            case GAMEOVER:
                System.out.println("vous avez gagné, partie terminée !");
                break;
            default:
                System.out.println("résultat indisponible.");
        }
    }

    @Override
    protected void retourDefense(Coordonnee c, int etat) {
        System.out.print("L'adversaire attaque en " + c + " : ");
        switch (etat) {
            case TOUCHE:
                System.out.println("un de vos navires est touché !");
                break;
            case COULE:
                System.out.println("un de vos navires est coulé !");
                break;
            case A_L_EAU:
                System.out.println("à l'eau.");
                break;
            case GAMEOVER:
                System.out.println("vous avez perdu !");
                break;
            default:
                System.out.println("résultat indisponible.");
        }
    }

    @Override
    public Coordonnee choixAttaque() {
        while (true) {
            System.out.println("\n--- " + getNom() + " ---");
            System.out.println("Votre grille :");
            System.out.println(getGrille());
            System.out.print("Coordonnées de l'attaque (ex. B7) : ");

            if (!SCANNER.hasNextLine()) {
                throw new IllegalStateException("Saisie interrompue : aucune coordonnée disponible.");
            }

            String saisie = SCANNER.nextLine().trim().toUpperCase();

            try {
                Coordonnee coordonnee = new Coordonnee(saisie);
                int taille = getTailleGrille();

                if (coordonnee.getLigne() >= taille || coordonnee.getColonne() >= taille) {
                    System.out.println("Cette coordonnée est en dehors de votre grille (" + taille + " x " + taille + ").");
                    continue;
                }

                if (getGrille().estTirRecu(coordonnee)) {
                    System.out.println("Vous avez déjà ciblé cette case. Choisissez-en une autre.");
                    continue;
                }

                return coordonnee;
            } catch (IllegalArgumentException e) {
                System.out.println("Coordonnée invalide. Format attendu : lettre + numéro (ex. B7).");
            }
        }
    }
}