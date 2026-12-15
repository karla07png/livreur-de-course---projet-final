
package JeuLivraison;

import Engine.Direction;

public final class FabriqueVoitures {

    private FabriqueVoitures() {}

    public static Voiture[] creer(
            int largeur, int hauteur, double facteur) {

        int[] xs = {
                426, 474, 938, 986, 1450, 1498,
                100, 1700, 100, 1700, 100, 1700
        };

        int[] ys = {
                100, 900, 500, 900, 600, 1250,
                378, 330, 762, 714, 1146, 1098
        };

        int[] vitesses = {
                3, 4, 3, 4, 3, 4,
                3, 4, 3, 4, 3, 4
        };

        Direction[] directions = {
                Direction.DOWN, Direction.UP,
                Direction.DOWN, Direction.UP,
                Direction.DOWN, Direction.UP,
                Direction.RIGHT, Direction.LEFT,
                Direction.RIGHT, Direction.LEFT,
                Direction.RIGHT, Direction.LEFT
        };

        Voiture[] voitures = new Voiture[xs.length];

        for (int i = 0; i < voitures.length; i++) {
            int vitesse = Math.max(
                    1, (int) Math.round(vitesses[i] * facteur)
            );

            voitures[i] = new Voiture(
                    largeur, hauteur, xs[i], ys[i],
                    vitesse, i % 6, directions[i]
            );
        }

        return voitures;
    }
}

