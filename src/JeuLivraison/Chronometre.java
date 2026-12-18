


package JeuLivraison;




public class Chronometre {

    private static final long NANOS_PAR_SECONDE = 1_000_000_000L;

    private int duree;
    private long debut;
    private long debutPause;
    private boolean enPause;

    public Chronometre(int duree) {
        recommencer(duree);
    }

    public void recommencer(int nouvelleDuree) {
        if (nouvelleDuree <= 0) {
            throw new IllegalArgumentException("Durée invalide");
        }

        duree = nouvelleDuree;
        debut = System.nanoTime();
        debutPause = 0;
        enPause = false;
    }

    public int getTempsRestant() {
        long maintenant = enPause ? debutPause : System.nanoTime();
        long ecoule = (maintenant - debut) / NANOS_PAR_SECONDE;

        return (int) Math.max(0, duree - ecoule);
    }

    public void appliquerPenalite(int secondes) {
        if (secondes > 0) {
            debut -= secondes * NANOS_PAR_SECONDE;
        }
    }

    public void mettreEnPause() {
        if (!enPause) {
            debutPause = System.nanoTime();
            enPause = true;
        }
    }

    public void reprendre() {
        if (enPause) {
            debut += System.nanoTime() - debutPause;
            enPause = false;
        }
    }

    public boolean estEnPause() {
        return enPause;
    }

    public boolean estTermine() {
        return getTempsRestant() == 0;
    }

    public int getDuree() {
        return duree;
    }
}
