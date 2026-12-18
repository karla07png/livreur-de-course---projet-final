
package JeuLivraison;

import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.SourceDataLine;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public final class GestionSons {

    private static final int FREQUENCE_ECHANTILLONNAGE = 44100;
    private static final int AMPLITUDE = 9000;
    private static final int OCTETS_PAR_ECHANTILLON = 2;
    private static final int DUREE_ATTAQUE = 300;
    private static final int DUREE_RELACHEMENT = 500;

    private static final AudioFormat FORMAT = new AudioFormat(
            FREQUENCE_ECHANTILLONNAGE, 16, 1, true, false
    );

    private static final ExecutorService EXECUTEUR =
            Executors.newSingleThreadExecutor(tache -> {
                Thread thread = new Thread(tache, "AudioJeuLivraison");
                thread.setDaemon(true);
                return thread;
            });

    private GestionSons() {
    }

    public static void livraison() {
        jouer(
                new int[]{660, 880},
                new int[]{100, 160}
        );
    }

    public static void collision() {
        jouer(
                new int[]{220, 160},
                new int[]{140, 180}
        );
    }

    public static void victoire() {
        jouer(
                new int[]{523, 659, 784, 1047},
                new int[]{160, 160, 160, 400}
        );
    }

    private static void jouer(int[] notes, int[] durees) {
        EXECUTEUR.execute(() -> reproduire(notes, durees));
    }

    private static void reproduire(int[] notes, int[] durees) {
        SourceDataLine ligne = null;

        try {
            ligne = AudioSystem.getSourceDataLine(FORMAT);
            ligne.open(FORMAT);
            ligne.start();

            for (int i = 0; i < notes.length; i++) {
                byte[] donnees = genererNote(notes[i], durees[i]);
                ligne.write(donnees, 0, donnees.length);
            }

            ligne.drain();

        } catch (Exception e) {
            System.err.println("Erreur audio : " + e.getMessage());
        } finally {
            if (ligne != null) {
                ligne.stop();
                ligne.close();
            }
        }
    }

    private static byte[] genererNote(int frequence, int dureeMs) {
        int nombreEchantillons =
                FREQUENCE_ECHANTILLONNAGE * dureeMs / 1000;

        byte[] donnees = new byte[
                nombreEchantillons * OCTETS_PAR_ECHANTILLON
                ];

        for (int i = 0; i < nombreEchantillons; i++) {
            double temps = (double) i / FREQUENCE_ECHANTILLONNAGE;

            double attaque = Math.min(
                    1.0, (double) i / DUREE_ATTAQUE
            );

            double relachement = Math.min(
                    1.0,
                    (double) (nombreEchantillons - i)
                            / DUREE_RELACHEMENT
            );

            double enveloppe = Math.min(attaque, relachement);

            double onde = Math.sin(
                    2 * Math.PI * frequence * temps
            );

            short valeur = (short) (
                    onde * enveloppe * AMPLITUDE
            );

            int position = i * OCTETS_PAR_ECHANTILLON;

            donnees[position] = (byte) valeur;
            donnees[position + 1] = (byte) (valeur >> 8);
        }

        return donnees;
    }

    public static void arreter() {
        EXECUTEUR.shutdown();
    }
}
