package JeuLivraison;

import Engine.Canvas;
import Engine.MovableActor;
import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.awt.Rectangle;

public class Chien extends MovableActor {

    private BufferedImage marche;
    private BufferedImage repos;
    private int compteur = 0;
    private int[] directionChien;
    private final RechercheCheminChien rechercheChemin = new RechercheCheminChien();

    public Chien(int largeur, int hauteur) {
        super(largeur, hauteur);

        setDimensions(64, 64);
        setSpeed(2);
        moveTo(1344, 896);

        try {
            marche = ImageIO.read(new File(
                    "resources/images/Root_Walk.png"));

            repos = ImageIO.read(new File(
                    "resources/images/Root_Idle.png"));

        } catch (IOException e) {
            throw new RuntimeException("Images du chien introuvables", e);
        }
    }

    public void poursuivre(Livreur livreur, CarteVille carte,
                           Voiture[] voitures) {
        super.update();

        if (directionChien == null || compteur % 8 == 0) {
            directionChien = rechercheChemin.chercher(this, livreur, carte, directionChien);
        }

        int dx = directionChien[0] * 2;
        int dy = directionChien[1] * 2;

        if (estSurRoute() || !voitureProche(dx, dy, voitures)) {
            avancerSiPossible(dx, dy, carte);
        }

        compteur++;
    }


    @Override
    public void draw(Canvas canvas) {
        dessiner(canvas, 0, 0);
    }

    public void dessiner(Canvas canvas, int cameraX, int cameraY) {

        int ligne = switch (getDirection()) {
            case UP -> 0;
            case LEFT -> 1;
            case RIGHT -> 2;
            case DOWN -> 3;
        };

        BufferedImage image = hasMoved() ? marche : repos;

        int colonne = (compteur / 10) % 4;

        BufferedImage pose = image.getSubimage(
                colonne * 64, ligne * 64, 64, 64);

        canvas.drawImage(pose,
                getX() - cameraX,
                getY() - cameraY);
    }

    public boolean toucheLivreur(Livreur livreur) {
        return getX() + 16 < livreur.getX() + livreur.getWidth()
                && getX() + getWidth() - 16 > livreur.getX()
                && getY() + 16 < livreur.getY() + livreur.getHeight()
                && getY() + getHeight() - 16 > livreur.getY();
    }

    public void reapparaitre(CarteVille carte, Livreur livreur) {

        for (int i = 0; i < 100; i++) {

            int x = (int) (Math.random()
                    * (carte.getLargeur() - getWidth() + 1));

            int y = (int) (Math.random()
                    * (carte.getHauteur() - getHeight() + 1));

            double distance = Math.hypot(
                    x - livreur.getX(),
                    y - livreur.getY());

            if (distance >= 450
                    && carte.estAccessible(x, y, getWidth(), getHeight())
                    && carte.estAccessible(x + 32, y + 32)) {

                moveTo(x, y);

                directionChien = null;
                return;
            }
        }
    }
    public boolean estProche(Livreur livreur) {
        double distance = Math.hypot(
                getX() - livreur.getX(),
                getY() - livreur.getY()
        );

        return distance <= 75;
    }

    public void dessinerImmobile(Canvas canvas, int x, int y) {
        BufferedImage pose = repos.getSubimage(0, 192, 64, 64);
        canvas.drawImage(pose, x, y);
    }

    private boolean avancerSiPossible(int dx, int dy, CarteVille carte) {

        int x = getX() + dx;
        int y = getY() + dy;

        if (!carte.estAccessible(x, y, getWidth(), getHeight())) {
            return false;
        }

        if (dx > 0) moveRight();
        else if (dx < 0) moveLeft();
        else if (dy > 0) moveDown();
        else if (dy < 0) moveUp();

        return true;
    }



    private boolean voitureProche(int dx, int dy, Voiture[] voitures) {
        Rectangle prochainePosition = new Rectangle(
                getX() + dx + 16,
                getY() + dy + 16,
                32, 32
        );

        for (Voiture voiture : voitures) {
            Rectangle danger = new Rectangle(
                    voiture.getX(),
                    voiture.getY(),
                    voiture.getWidth(),
                    voiture.getHeight()
            );

            danger.grow(50, 50);

            if (prochainePosition.intersects(danger)) {
                return true;
            }
        }

        return false;
    }

    public boolean estSurRoute() {
        return estSurRoute(getX(), getY());
    }

    public boolean estSurRoute(int x, int y) {
        x += getWidth() / 2;
        y += getHeight() / 2;

        for (int rx = 416; rx <= 1440; rx += 512) {
            if (x >= rx && x < rx + 96) {
                return true;
            }
        }

        for (int ry = 320; ry <= 1088; ry += 384) {
            if (y >= ry && y < ry + 96) {
                return true;
            }
        }

        return false;
    }

}