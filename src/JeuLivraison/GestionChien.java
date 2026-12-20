
package JeuLivraison;

import Engine.GamePad;

public class GestionChien {
    private static final long DUREE_RALENTISSEMENT = 3_000_000_000L;

    private final GamePad clavier;
    private final Chien chien;

    private boolean capture;
    private boolean enCage;
    private boolean toucheE;
    private long derniereMorsure;

    public Chien getChien() {
        return chien;
    }

    public GestionChien(GamePad clavier, Chien chien) {
        this.clavier = clavier;
        this.chien = chien;
    }

    public void update(Livreur livreur, CarteVille carte, Voiture[] voitures) {
        boolean e = clavier.isCapturePressed();

        if (e && !toucheE) {
            int[] cage = carte.trouverCage(livreur);

            if (capture && cage != null) {
                capture = false;
                enCage = true;
                chien.moveTo(cage[0] - 16, cage[1] - 40);
            } else if (!capture && !enCage && chien.estProche(livreur)) {
                capture = true;
            }
        }

        toucheE = e;

        if (!capture && !enCage) {
            chien.poursuivre(livreur, carte, voitures);
        }
    }

    public void apresLivraison(CarteVille carte, Livreur livreur) {
        if (capture || enCage) {
            capture = false;
            enCage = false;
            chien.reapparaitre(carte, livreur);
        }
    }

    public void enregistrerMorsure() {
        derniereMorsure = System.nanoTime();
    }

    public boolean estRalenti() {
        return derniereMorsure != 0
                && System.nanoTime() - derniereMorsure < DUREE_RALENTISSEMENT;
    }

    public Chien getChienActif() {
        return !capture && !enCage ? chien : null;
    }

    public boolean estCapture() {
        return capture;
    }

    public boolean estEnCage() {
        return enCage;
    }
}
