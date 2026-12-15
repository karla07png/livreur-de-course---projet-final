


package JeuLivraison;

    public class Chronometre {

        private static final long NANOS_PAR_SECONDE = 1_000_000_000L;

        private int duree;
        private long debut;

        public Chronometre(int duree) {
            if (duree <= 0) {
                throw new IllegalArgumentException("Durée invalide");
            }
            recommencer(duree);
        }

        public void recommencer(int nouvelleDuree) {
            if (nouvelleDuree <= 0) {
                throw new IllegalArgumentException("Durée invalide");
            }

            this.duree = nouvelleDuree;
            this.debut = System.nanoTime();
        }

        public int getTempsRestant() {
            long ecoule = (System.nanoTime() - debut)
                    / NANOS_PAR_SECONDE;

            return (int) Math.max(0, duree - ecoule);
        }

        public void appliquerPenalite(int secondes) {
            if (secondes > 0) {
                debut -= secondes * NANOS_PAR_SECONDE;
            }
        }

        public boolean estTermine() {
            return getTempsRestant() == 0;
        }

        public int getDuree() {
            return duree;
        }
    }



