package batailleNavale;

import static org.junit.jupiter.api.Assertions.*;

import java.util.HashSet;
import java.util.Set;

import org.junit.jupiter.api.Test;

class BatailleNavaleTest {

    @Test
    void coordonneeParseEtCompareCorrectement() {
        Coordonnee a1 = new Coordonnee(" a1 ");
        Coordonnee autreA1 = new Coordonnee(0, 0);

        assertEquals(autreA1, a1);
        assertEquals(a1.hashCode(), autreA1.hashCode());
        assertEquals("A1", a1.toString());
        assertTrue(new HashSet<Coordonnee>().add(a1));
        assertFalse(new HashSet<Coordonnee>() {{
            add(a1);
        }}.contains(new Coordonnee("B1")));
    }

    @Test
    void coordonneeRefuseLesValeursInvalides() {
        assertThrows(IllegalArgumentException.class, () -> new Coordonnee((String) null));
        assertThrows(IllegalArgumentException.class, () -> new Coordonnee("A0"));
        assertThrows(IllegalArgumentException.class, () -> new Coordonnee("A27"));
        assertThrows(IllegalArgumentException.class, () -> new Coordonnee("AA1"));
        assertThrows(IllegalArgumentException.class, () -> new Coordonnee(26, 0));
    }

    @Test
    void navireAccepteSesCasesEtNeComptePasDeuxFoisLeMemeTir() {
        Navire navire = new Navire(new Coordonnee("B2"), 3, false);

        assertTrue(navire.contient(new Coordonnee("B2")));
        assertTrue(navire.contient(new Coordonnee("D2")));
        assertFalse(navire.contient(new Coordonnee("E2")));

        assertTrue(navire.recoitTir(new Coordonnee("B2")));
        assertTrue(navire.recoitTir(new Coordonnee("B2")));
        assertEquals(1, navire.getPartiesTouchees().length);
        assertFalse(navire.estCoule());
    }

    @Test
    void navireCouleQuandToutesSesCasesSontTouchees() {
        Navire navire = new Navire(new Coordonnee("A1"), 2, true);

        navire.recoitTir(new Coordonnee("A1"));
        assertFalse(navire.estCoule());

        navire.recoitTir(new Coordonnee("A2"));
        assertTrue(navire.estCoule());
    }

    @Test
    void navireRefuseUnPlacementHorsLimites() {
        assertThrows(IllegalArgumentException.class,
            () -> new Navire(new Coordonnee("Z26"), 2, true));
        assertThrows(IllegalArgumentException.class,
            () -> new Navire(null, 2, false));
        assertThrows(IllegalArgumentException.class,
            () -> new Navire(new Coordonnee("A1"), 0, false));
    }

    @Test
    void grilleRefuseChevauchementEtAdjacenceOrthogonale() {
        GrilleNavale grille = new GrilleNavale(6, 3);

        assertTrue(grille.ajouteNavire(new Navire(new Coordonnee("A1"), 2, false)));
        assertFalse(grille.ajouteNavire(new Navire(new Coordonnee("B1"), 2, true)));
        assertFalse(grille.ajouteNavire(new Navire(new Coordonnee("C1"), 2, false)));
        assertTrue(grille.ajouteNavire(new Navire(new Coordonnee("F6"), 1, false)));
    }

    @Test
    void grilleSuitLesTirsEtRefuseLesDoublons() {
        GrilleNavale grille = new GrilleNavale(5, 1);
        assertTrue(grille.ajouteNavire(new Navire(new Coordonnee("A1"), 2, false)));

        assertTrue(grille.recoitTir(new Coordonnee("A1")));
        assertTrue(grille.estTouche(new Coordonnee("A1")));
        assertFalse(grille.recoitTir(new Coordonnee("A1")));
        assertTrue(grille.recoitTir(new Coordonnee("E5")));
        assertTrue(grille.estALEau(new Coordonnee("E5")));
        assertFalse(grille.recoitTir(new Coordonnee("F5")));
    }

    @Test
    void grilleEstPerdueUniquementQuandTousLesNaviresSontCoules() {
        GrilleNavale grille = new GrilleNavale(5, 1);
        assertTrue(grille.ajouteNavire(new Navire(new Coordonnee("A1"), 2, false)));

        assertFalse(grille.perdu());
        grille.recoitTir(new Coordonnee("A1"));
        assertFalse(grille.perdu());
        grille.recoitTir(new Coordonnee("B1"));
        assertTrue(grille.perdu());
    }

    @Test
    void chaqueNiveauDIAttaqueChaqueCaseAuPlusUneFois() {
        GrilleNavale grille = new GrilleNavale(4, 1);
        assertTrue(grille.ajouteNavire(new Navire(new Coordonnee("A1"), 1, false)));

        verifierAttaquesSansDoublon(new JoueurAuto(grille), 4);
        verifierAttaquesSansDoublon(new JoueurAutoNiveau1(grille), 4);
        verifierAttaquesSansDoublon(new JoueurAutoNiveau2(grille), 4);
    }

    @Test
    void niveau2PoursuitUnNavireTouchePuisEviteLesCasesAutourDuNavireCoule() {
        GrilleNavale grille = new GrilleNavale(6, 1);
        assertTrue(grille.ajouteNavire(
            new Navire(new Coordonnee("A1"), 2, false)
        ));
        JoueurAutoNiveau2 joueur = new JoueurAutoNiveau2(grille);

        Coordonnee premierTir = joueur.choixAttaque();
        joueur.retourAttaque(premierTir, Joueur.TOUCHE);

        Coordonnee tirDePoursuite = joueur.choixAttaque();
        assertTrue(premierTir.voisine(tirDePoursuite),
            "Après avoir touché, le niveau 2 doit viser une case voisine.");

        joueur.retourAttaque(tirDePoursuite, Joueur.COULE);

        Coordonnee tirSuivant = joueur.choixAttaque();
        assertFalse(premierTir.voisine(tirSuivant),
            "Le niveau 2 ne doit plus viser les voisines du navire coulé.");
        assertFalse(tirDePoursuite.voisine(tirSuivant),
            "Le niveau 2 ne doit plus viser les voisines du navire coulé.");
    }


    @Test
    void placementAutomatiqueRemplitTouteLaFlotte() {
        GrilleNavale grille = new GrilleNavale(8, new int[] {3, 2, 1});

        assertTrue(grille.estFlotteComplete());
        assertEquals(3, grille.getNombreNavires());
        assertFalse(grille.perdu());
    }

    @Test
    void unePartieCompleteSeTermineQuandUneFlotteEstCoulee() {
        GrilleNavale grille1 = new GrilleNavale(4, 1);
        GrilleNavale grille2 = new GrilleNavale(4, 1);
        assertTrue(grille1.ajouteNavire(new Navire(new Coordonnee("A1"), 1, false)));
        assertTrue(grille2.ajouteNavire(new Navire(new Coordonnee("A1"), 1, false)));

        JoueurDeterministe joueur1 = new JoueurDeterministe(grille1, "Joueur test 1");
        JoueurDeterministe joueur2 = new JoueurDeterministe(grille2, "Joueur test 2");

        joueur1.jouerAvec(joueur2);

        assertFalse(grille1.perdu());
        assertTrue(grille2.perdu());
    }

    @Test
    void defenseRefuseUnTirHorsGrilleOuDejaEffectue() {
        GrilleNavale grille = new GrilleNavale(4, 1);
        assertTrue(grille.ajouteNavire(new Navire(new Coordonnee("A1"), 1, false)));
        JoueurAuto joueur = new JoueurAuto(grille);

        assertEquals(Joueur.A_L_EAU, joueur.defendre(new Coordonnee("D4")));
        assertThrows(IllegalArgumentException.class,
            () -> joueur.defendre(new Coordonnee("D4")));
        assertThrows(IllegalArgumentException.class,
            () -> joueur.defendre(new Coordonnee("E1")));
    }

    private static class JoueurDeterministe extends JoueurAvecGrille {
        private final boolean[][] casesCiblees;
        private int prochaineCase;

        JoueurDeterministe(GrilleNavale grille, String nom) {
            super(grille, nom);
            this.casesCiblees = new boolean[grille.getTaille()][grille.getTaille()];
        }

        @Override
        public Coordonnee choixAttaque() {
            int taille = getTailleGrille();
            while (prochaineCase < taille * taille) {
                int index = prochaineCase++;
                int ligne = index / taille;
                int colonne = index % taille;
                if (!casesCiblees[ligne][colonne]) {
                    casesCiblees[ligne][colonne] = true;
                    return new Coordonnee(ligne, colonne);
                }
            }
            throw new IllegalStateException("Toutes les cases ont été ciblées.");
        }

        @Override
        protected void retourAttaque(Coordonnee c, int etat) {
            // Aucun affichage nécessaire pour ce test.
        }

        @Override
        protected void retourDefense(Coordonnee c, int etat) {
            // Aucun affichage nécessaire pour ce test.
        }
    }

    private void verifierAttaquesSansDoublon(JoueurAuto joueur, int taille) {
        Set<Coordonnee> attaques = new HashSet<>();
        for (int i = 0; i < taille * taille; i++) {
            Coordonnee attaque = joueur.choixAttaque();
            assertNotNull(attaque);
            assertTrue(attaque.getLigne() >= 0 && attaque.getLigne() < taille);
            assertTrue(attaque.getColonne() >= 0 && attaque.getColonne() < taille);
            assertTrue(attaques.add(attaque), "L'IA a proposé une case déjà ciblée : " + attaque);
        }
        assertThrows(IllegalStateException.class, joueur::choixAttaque);
    }
}
