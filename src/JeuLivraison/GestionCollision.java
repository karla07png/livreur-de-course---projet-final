
package JeuLivraison;

public class GestionCollision{

    public static final int PENALITE_VOITURE = 10;
    public static final int PENALITE_CHIEN = 5;

    private static final long DELAI_CHOC =
            2_000_000_000L;

    private long dernierChoc;
    private boolean contactVoiture;
    private boolean contactChien;

    public GestionCollision() {
        recommencer();
    }

    public int verifierCollisions(
            boolean toucheVoiture,
            boolean toucheChien) {

        long maintenant = System.nanoTime();
        int penalite = 0;

        if (maintenant - dernierChoc >= DELAI_CHOC) {
            if (toucheVoiture && !contactVoiture) {
                penalite = PENALITE_VOITURE;
            } else if (toucheChien && !contactChien) {
                penalite = PENALITE_CHIEN;
            }

            if (penalite > 0) {

                dernierChoc = maintenant;
            }
        }

        contactVoiture = toucheVoiture;
        contactChien = toucheChien;

        return penalite;
    }

    public void recommencer() {
        dernierChoc = System.nanoTime() - DELAI_CHOC;
        contactVoiture = false;
        contactChien = false;
    }
}
