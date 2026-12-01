package JeuLivraison;

import Engine.Canvas;
import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.awt.Color;
import java.awt.Graphics2D;

public class CarteVille {
    private final BufferedImage image;
    private final BufferedImage arbre;
    private final int[][] arbres = {
            {32, 32}, {288, 64}, {608, 96},
            {800, 96}, {1120, 96}, {1792, 96},
            {32, 544}, {320, 576}, {608, 576},
            {1248, 576}, {1696, 608},
            {64, 960}, {640, 960}, {1184, 960},
            {1728, 960}, {32, 1312},
            {320, 1312}, {672, 1312}
    };
    private final BufferedImage decor;

    public CarteVille() {
        try {
            image = ImageIO.read(new File("resources/images/ville_2d.png"));
            if (image == null) throw new IOException("Image invalide");
            arbre = ImageIO.read(
                    new File("resources/images/tree_oak.png"));
            decor = creerDecor();
        } catch (IOException e) {
            throw new RuntimeException("Carte introuvable", e);
        }
    }

    private BufferedImage creerDecor() throws IOException {

        BufferedImage sapin = ImageIO.read(
                new File("resources/images/tree_pine.png"));

        BufferedImage maisonBleue = ImageIO.read(
                new File("resources/images/house_small_blue.png"));

        BufferedImage maisonBrique = ImageIO.read(
                new File("resources/images/house_small_brick.png"));

        BufferedImage cafe = ImageIO.read(
                new File("resources/images/shop_cafe.png"));

        BufferedImage fleurs = ImageIO.read(
                new File("resources/images/flowers_red.png"));

        BufferedImage resultat = new BufferedImage(
                getLargeur(), getHauteur(),
                BufferedImage.TYPE_INT_ARGB);

        Graphics2D g = resultat.createGraphics();

        g.drawImage(image, 0, 0, null);

        int[] maisonsX = {96, 640, 1152, 1664};
        int[] maisonsY = {96, 512, 896, 1248};

        int[][] cages = {
                {288, 160}, {1248, 160},
                {1792, 544}, {288, 960},
                {1248, 1312}, {1792, 1312}
        };

        g.setColor(new Color(133, 185, 120));

        for (int[] position : arbres) {
            g.fillRect(position[0], position[1], 32, 32);
        }

        for (int mx : maisonsX) {
            for (int my : maisonsY) {
                g.fillRect(mx, my, 64, 64);
            }
        }

        for (int[] cage : cages) {
            g.fillRect(cage[0], cage[1], 32, 32);
        }

        int i = 0;

        for (int mx : maisonsX) {
            for (int my : maisonsY) {

                BufferedImage batiment;

                if (i == 5 || i == 10) {
                    batiment = cafe;
                } else if ((i + i / 4) % 2 == 0) {
                    batiment = maisonBleue;
                } else {
                    batiment = maisonBrique;
                }

                g.drawImage(batiment, mx, my, null);

                g.drawImage(fleurs, mx + 72, my + 8, null);
                g.drawImage(fleurs, mx + 72, my + 32, null);

                i++;
            }
        }

        for (int j = 0; j < arbres.length; j++) {

            int[] position = arbres[j];

            BufferedImage sprite = j % 2 == 0
                    ? arbre : sapin;

            g.drawImage(sprite,
                    position[0] + 16 - sprite.getWidth() / 2,
                    position[1] + 32 - sprite.getHeight(),
                    null);
        }

        for (int[] cage : cages) {
            dessinerCage(g, cage[0], cage[1]);
        }

        g.dispose();

        return resultat;
    }

    private void dessinerCage(Graphics2D g, int x, int y) {

        g.setColor(new Color(65, 70, 75));
        g.fillRect(x, y, 32, 32);

        g.setColor(new Color(120, 125, 130));
        g.fillRect(x + 3, y + 3, 26, 26);

        g.setColor(new Color(210, 215, 220));

        for (int i = 5; i < 30; i += 6) {
            g.fillRect(x + i, y + 3, 2, 26);
        }

        g.fillRect(x + 2, y + 3, 28, 3);
        g.fillRect(x + 2, y + 26, 28, 3);

        g.setColor(new Color(45, 50, 55));
        g.drawRect(x, y, 31, 31);
        g.fillRect(x + 20, y + 14, 4, 5);
    }

    public int getLargeur() {
        return image.getWidth();
    }

    public int getHauteur() {
        return image.getHeight();
    }

    public void dessiner(Canvas canvas, int cameraX, int cameraY) {
        canvas.drawImage(decor, -cameraX, -cameraY);
    }

    private boolean toucheObstacle(int x, int y) {

        int[][] obstacles = {
                // Arbre
                {32, 32}, {288, 64}, {608, 96},
                {800, 96}, {1120, 96}, {1792, 96},
                {32, 544}, {320, 576}, {608, 576},
                {1248, 576}, {1696, 608},
                {64, 960}, {640, 960}, {1184, 960},
                {1728, 960}, {32, 1312},
                {320, 1312}, {672, 1312},

                // Cage
                {288, 160}, {1248, 160},
                {1792, 544}, {288, 960},
                {1248, 1312}, {1792, 1312}
        };

        for (int[] obstacle : obstacles) {
            if (x >= obstacle[0] && x < obstacle[0] + 32
                    && y >= obstacle[1] && y < obstacle[1] + 32) {
                return true;
            }
        }

        return false;
    }

    public boolean estAccessible(int x, int y) {

        if (toucheObstacle(x, y)) {
            return false;
        }

        int[] maisonsX = {96, 640, 1152, 1664};
        int[] maisonsY = {96, 512, 896, 1248};

        for (int mx : maisonsX) {
            for (int my : maisonsY) {
                if (x >= mx && x < mx + 64
                        && y >= my && y < my + 64) {
                    return false;
                }
            }
        }

        return true;
    }

    public boolean estAccessible(int x, int y,
                                 int largeur, int hauteur) {

        if (x < 0 || y < 0
                || x + largeur > getLargeur()
                || y + hauteur > getHauteur()) {
            return false;
        }

        int gauche = x + largeur / 2 - 3;
        int droite = x + largeur / 2 + 3;
        int bas = y + hauteur - 1;
        int haut = bas - 4;

        return estAccessible(gauche, haut)
                && estAccessible(droite, haut)
                && estAccessible(gauche, bas)
                && estAccessible(droite, bas);

    }

    public boolean estPelouse(int x, int y) {
        if (x < 0 || y < 0 || x >= getLargeur() || y >= getHauteur()) {
            return false;
        }

        return (image.getRGB(x, y) & 0xFFFFFF) == 0x85B978;
    }


    public int[] trouverCage(Livreur livreur) {

        int[][] cages = {
                {288, 160}, {1248, 160},
                {1792, 544}, {288, 960},
                {1248, 1312}, {1792, 1312}
        };

        for (int[] cage : cages) {
            double distance = Math.hypot(
                    livreur.getX() + livreur.getWidth() / 2 - (cage[0] + 16),
                    livreur.getY() + livreur.getHeight() - (cage[1] + 16)
            );

            if (distance <= 60) {
                return cage;
            }
        }

        return null;
    }

}
