
package JeuLivraison;

public class GestionEffets {
    private static final long DUREE_MESSAGE = 2_000_000_000L;
    private static final long DUREE_FLASH = 300_000_000L;
    private static final long DUREE_ANIMATION = 1_200_000_000L;

    private long dernierMessage;
    private long derniereAnimationLivraison;
    private String message = "";
    private int typeDerniereCollision;

    public void recommencer() {
        dernierMessage = 0;
        derniereAnimationLivraison = 0;
        message = "";
        typeDerniereCollision = 0;
    }

    public void collision(int penalite) {
        typeDerniereCollision = penalite;
        dernierMessage = System.nanoTime();

        message = penalite == GestionCollision.PENALITE_VOITURE
                ? "ACCIDENT : -10 secondes"
                : "MORSURE : -5 secondes";
    }

    public void livraison() {
        derniereAnimationLivraison = System.nanoTime();
    }

    public String getMessage() {
        return System.nanoTime() - dernierMessage < DUREE_MESSAGE
                ? message : "";
    }

    public int getTypeDerniereCollision() {
        return typeDerniereCollision;
    }

    public boolean effetCollisionActif() {
        return typeDerniereCollision != 0
                && System.nanoTime() - dernierMessage < DUREE_FLASH;
    }

    public boolean animationLivraisonActive() {
        return derniereAnimationLivraison != 0
                && System.nanoTime() - derniereAnimationLivraison < DUREE_ANIMATION;
    }

    public double progressionAnimationLivraison() {
        return Math.min(1.0,
                (System.nanoTime() - derniereAnimationLivraison)
                        / (double) DUREE_ANIMATION);
    }
}
