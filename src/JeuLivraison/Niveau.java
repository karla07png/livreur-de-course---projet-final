
package JeuLivraison;

public class Niveau {
    private final int numero;
    private final int objectifLivraisons;
    private final int dureeSecondes;
    private final int recompensePieces;
    private final double multiplicateurVitesse;

    public Niveau(int numero, int objectifLivraisons,
                  int dureeSecondes, int recompensePieces,
                  double multiplicateurVitesse) {
        this.numero = numero;
        this.objectifLivraisons = objectifLivraisons;
        this.dureeSecondes = dureeSecondes;
        this.recompensePieces = recompensePieces;
        this.multiplicateurVitesse = multiplicateurVitesse;
    }

    public int getNumero() {
        return numero;
    }

    public int getObjectifLivraisons() {
        return objectifLivraisons;
    }

    public int getDureeSecondes() {
        return dureeSecondes;
    }

    public int getRecompensePieces() {
        return recompensePieces;
    }

    public double getMultiplicateurVitesse() {
        return multiplicateurVitesse;
    }
}
