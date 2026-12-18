
package JeuLivraison;

import java.util.Arrays;
import java.util.Comparator;
import java.util.PriorityQueue;

public class RechercheCheminChien {
    private static final int TAILLE_CASE = 16;
    private static final int COUT_ROUTE = 20000;

    public int[] chercher(Chien chien, Livreur livreur, CarteVille carte,
                          int[] directionPrecedente) {
        int taille = TAILLE_CASE;

        int cibleX = livreur.getX()
                + (livreur.getWidth() - chien.getWidth()) / 2;
        int cibleY = livreur.getY()
                + (livreur.getHeight() - chien.getHeight()) / 2;

        int[][] couts = new int
                [carte.getLargeur() / taille + 1]
                [carte.getHauteur() / taille + 1];

        for (int[] ligne : couts) {
            Arrays.fill(ligne, Integer.MAX_VALUE);
        }

        PriorityQueue<int[]> file = new PriorityQueue<>(
                Comparator.comparingDouble(p ->
                        p[4] + (Math.abs(p[0] - cibleX)
                                + Math.abs(p[1] - cibleY)) / (double) taille
                                + (directionPrecedente != null
                                && (p[2] != directionPrecedente[0]
                                || p[3] != directionPrecedente[1]) ? 0.25 : 0)));

        int[] depart = {chien.getX(), chien.getY(), 0, 0, 0};
        int[] meilleur = depart;

        file.add(depart);
        couts[chien.getX() / taille][chien.getY() / taille] = 0;

        int[][] directions = {
                {1, 0}, {-1, 0}, {0, 1}, {0, -1}
        };

        while (!file.isEmpty()) {
            int[] courant = file.poll();

            if (courant[4] > couts[courant[0] / taille]
                    [courant[1] / taille]) {
                continue;
            }

            double distance = Math.hypot(
                    courant[0] - cibleX, courant[1] - cibleY);

            if (distance < Math.hypot(
                    meilleur[0] - cibleX, meilleur[1] - cibleY)) {
                meilleur = courant;
            }

            if (distance <= taille) {
                break;
            }

            for (int[] d : directions) {
                int x = courant[0] + d[0] * taille;
                int y = courant[1] + d[1] * taille;

                if (x < 0 || y < 0
                        || x + chien.getWidth() > carte.getLargeur()
                        || y + chien.getHeight() > carte.getHauteur()) {
                    continue;
                }

                if (!carte.estAccessible(x, y,
                        chien.getWidth(), chien.getHeight())) {
                    continue;
                }

                int cout = courant[4]
                        + (chien.estSurRoute(x, y) ? COUT_ROUTE : 1);

                if (cout >= couts[x / taille][y / taille]) {
                    continue;
                }

                couts[x / taille][y / taille] = cout;

                file.add(new int[]{
                        x, y,
                        courant == depart ? d[0] : courant[2],
                        courant == depart ? d[1] : courant[3],
                        cout
                });
            }
        }

        return new int[]{meilleur[2], meilleur[3]};
    }
}

