
package JeuLivraison;

import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.SourceDataLine;

public final class MusiqueFond {

    private static final int ECHANTILLONNAGE = 22050;
    private static final double VOLUME = 0.08;

    private static final int[] NOTES = {
            262, 330, 392, 330,
            294, 349, 440, 349,
            330, 392, 494, 392,
            262, 330, 392, 330
    };

    private static volatile boolean active;
    private static Thread threadMusique;

    private MusiqueFond() {
    }


    public static synchronized void demarrer() {
        if (threadMusique != null && threadMusique.isAlive()) {
            return;
        }

        active = true;
        threadMusique = new Thread(MusiqueFond::jouerEnBoucle);
        threadMusique.setDaemon(true);
        threadMusique.setName("MusiqueFondJeuLivraison");
        threadMusique.start();
    }

    private static void jouerEnBoucle() {
        AudioFormat format = new AudioFormat(
                ECHANTILLONNAGE, 16, 1, true, false
        );

        try (SourceDataLine ligne =
                     AudioSystem.getSourceDataLine(format)) {

            ligne.open(format);
            ligne.start();

            while (active && !Thread.currentThread().isInterrupted()) {
                for (int note : NOTES) {
                    if (!active || Thread.currentThread().isInterrupted()) {
                        break;
                    }

                    byte[] donnees = genererNote(note, 350);
                    ligne.write(donnees, 0, donnees.length);
                }
            }

        } catch (Exception e) {
            System.err.println("Musique indisponible : " + e.getMessage());
        } finally {
            active = false;
        }
    }

    private static byte[] genererNote(int frequence, int dureeMs) {
        int nombre = ECHANTILLONNAGE * dureeMs / 1000;
        byte[] donnees = new byte[nombre * 2];

        for (int i = 0; i < nombre; i++) {
            double temps = (double) i / ECHANTILLONNAGE;
            double progression = (double) i / nombre;

            double enveloppe = Math.min(
                    1.0,
                    Math.min(progression * 15,
                            (1 - progression) * 15)
            );

            double onde = Math.sin(
                    2 * Math.PI * frequence * temps
            );

            short valeur = (short) (
                    onde * VOLUME * enveloppe * 32767
            );

            donnees[i * 2] = (byte) valeur;
            donnees[i * 2 + 1] = (byte) (valeur >> 8);
        }

        return donnees;
    }

    public static synchronized void arreter() {
        active = false;

        if (threadMusique != null) {
            threadMusique.interrupt();
        }
    }
}
