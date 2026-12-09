package batailleNavale;

public final class Coordonnee implements Comparable<Coordonnee> {

    private final int ligne;
    private final int colonne;

    public Coordonnee(int ligne, int colonne) {
        if (ligne < 0 || ligne > 25 || colonne < 0 || colonne > 25) {
            throw new IllegalArgumentException("La ligne et la colonne doivent être comprises entre 0 et 25.");
        }
        this.ligne = ligne;
        this.colonne = colonne;
    }

    /** Construit une coordonnée depuis un format tel que A1 ou Z26. */
    public Coordonnee(String saisie) {
        if (saisie == null) {
            throw new IllegalArgumentException("La coordonnée ne peut pas être nulle.");
        }

        String valeur = saisie.trim().toUpperCase(java.util.Locale.ROOT);
        if (!valeur.matches("[A-Z](?:[1-9]|1[0-9]|2[0-6])")) {
            throw new IllegalArgumentException("Format attendu : lettre A-Z suivie d'un numéro entre 1 et 26 (ex. B7).");
        }

        this.colonne = valeur.charAt(0) - 'A';
        this.ligne = Integer.parseInt(valeur.substring(1)) - 1;
    }

    public int getLigne() {
        return ligne;
    }

    public int getColonne() {
        return colonne;
    }

    @Override
    public String toString() {
        return String.valueOf((char) ('A' + colonne)) + (ligne + 1);
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (!(obj instanceof Coordonnee)) return false;
        Coordonnee autre = (Coordonnee) obj;
        return ligne == autre.ligne && colonne == autre.colonne;
    }

    @Override
    public int hashCode() {
        return 31 * ligne + colonne;
    }

    public boolean voisine(Coordonnee autre) {
        if (autre == null || equals(autre)) return false;
        return (colonne == autre.colonne && Math.abs(ligne - autre.ligne) == 1)
            || (ligne == autre.ligne && Math.abs(colonne - autre.colonne) == 1);
    }

    @Override
    public int compareTo(Coordonnee autre) {
        if (autre == null) {
            throw new NullPointerException("La coordonnée à comparer ne peut pas être nulle.");
        }
        int comparaisonLigne = Integer.compare(ligne, autre.ligne);
        return comparaisonLigne != 0 ? comparaisonLigne : Integer.compare(colonne, autre.colonne);
    }
}