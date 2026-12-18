
package JeuLivraison;

import Engine.Canvas;
import java.awt.Color;

public class AffichageHUD {


    private static final Color FOND = new Color(32, 53, 47);
    private static final Color PANNEAU = new Color(49, 76, 64);
    private static final Color OR = new Color(245, 199, 107);
    private static final Color BLANC = new Color(245, 240, 223);
    private static final Color ALERTE = new Color(233, 121, 96);


    private final long debutAnimation = System.nanoTime();
    private final java.util.Random hasardAnimation = new java.util.Random(42);


    public void dessiner(Canvas c, GestionPartie p, int largeur, int hauteur) {
        int niveau = p.getNiveau().getNumero();
        int score = p.getLivraison().getScore();
        int objectif = p.getNiveau().getObjectifLivraisons();
        int pieces = p.getPieces();
        int temps = p.getChronometre().getTempsRestant();
        int duree = p.getChronometre().getDuree();

        c.drawRectangle(0, 0, largeur, 48, FOND);
        c.drawRectangle(0, 46, largeur, 2, OR);

        c.drawRectangle(8, 6, 156, 35, PANNEAU);
        c.drawRectangle(8, 6, 3, 35, OR);
        c.drawString(18, 20, "NIVEAU " + niveau, OR);
        c.drawString(18, 36, "COLIS  " + score + " / " + objectif, BLANC);

        int centre = largeur / 2 - 43;
        c.drawRectangle(centre, 9, 86, 29, PANNEAU);
        c.drawString(centre + 13, 28, "OR : " + pieces, OR);

        int xTemps = largeur - 125;
        c.drawRectangle(xTemps, 6, 117, 35, PANNEAU);

        Color couleurTemps = temps <= 10
                ? new Color(255, 100, 100)
                : OR;

        c.drawString(
                xTemps + 35,
                21,
                String.format("%02d:%02d", temps / 60, temps % 60),
                couleurTemps
        );

        c.drawRectangle(xTemps + 9, 30, 99, 4, new Color(83, 98, 104));

        int progression = duree > 0
                ? Math.max(0, Math.min(99, 99 * temps / duree))
                : 0;

        if (progression > 0) {
            c.drawRectangle(xTemps + 9, 30, progression, 4, couleurTemps);
        }

        if (p.getMessage() != null && !p.getMessage().isEmpty()) {
            dessinerMessage(c, p.getMessage(), largeur);
        }

        dessinerAnimationLivraison(c, p, largeur);
    }

    private void dessinerMessage(Canvas c, String message, int largeur) {
        int x = largeur / 2 - 125;

        c.drawRectangle(x, 58, 250, 34, new Color(92, 38, 38));
        c.drawRectangle(x + 3, 61, 244, 28, new Color(42, 30, 34));
        c.drawString(x + 12, 80, message, new Color(255, 215, 145));
    }


    public void dessinerFin(Canvas c, GestionPartie p, int largeur, int hauteur) {


        int x = largeur / 2 - 190;
        int y = hauteur / 2 - 145;

        c.drawRectangle(0, 0, largeur, hauteur,
                new Color(0, 0, 0, 180));

        if (p.jeuTermine()) {


            dessinerConfettis(c, largeur, hauteur);
            Color fondVictoire = new Color(32, 53, 47);
            Color panneauVictoire = new Color(49, 76, 64);
            Color orVictoire = new Color(245, 199, 107);
            Color blancVictoire = new Color(245, 240, 223);

            c.drawRectangle(x, y, 380, 290, orVictoire);
            c.drawRectangle(x + 4, y + 4, 372, 282, fondVictoire);

            c.drawString(x + 152, y + 38, "★ ★ ★", orVictoire);
            c.drawString(x + 95, y + 65, "MISSION ACCOMPLIE !", orVictoire);
            c.drawString(x + 75, y + 91, "Tu as termine les 3 niveaux !", blancVictoire);

            c.drawRectangle(x + 35, y + 111, 145, 84, panneauVictoire);
            c.drawRectangle(x + 200, y + 111, 145, 84, panneauVictoire);

            c.drawString(x + 64, y + 139, "LIVRAISONS", blancVictoire);
            c.drawString(x + 95, y + 169, "16", orVictoire);

            c.drawString(x + 242, y + 139, "PIECES", blancVictoire);
            c.drawString(x + 252, y + 169, "" + p.getPieces(), orVictoire);

            c.drawString(x + 90, y + 217, "BRAVO, CHAMPION !", orVictoire);

            c.drawRectangle(x + 60, y + 225, 260, 40, orVictoire);
            c.drawString(x + 155, y + 250, "REJOUER", Color.BLACK);

            return;
        }



        if (!p.niveauReussi()) {
            c.drawRectangle(x, y, 380, 290, ALERTE);
            c.drawRectangle(x + 4, y + 4, 372, 282, FOND);

            c.drawString(x + 125, y + 45, "TEMPS ECOULE !", ALERTE);

            c.drawString(x + 95, y + 90,
                    "Niveau : " + p.getNiveau().getNumero(), BLANC);

            c.drawString(x + 95, y + 120,
                    "Livraisons : " + p.getLivraison().getScore()
                            + " / " + p.getNiveau().getObjectifLivraisons(), BLANC);

            c.drawString(x + 95, y + 150,
                    "Pieces : " + p.getPieces(), OR);

            c.drawString(x + 95, y + 190,
                    "Tu peux faire mieux !", BLANC);

            c.drawRectangle(x + 60, y + 225, 260, 40, OR);
            c.drawString(x + 130, y + 250,
                    "RECOMMENCER", Color.BLACK);

            return;
        }


        c.drawRectangle(x, y, 380, 290, OR);
        c.drawRectangle(x + 3, y + 3, 374, 284, FOND);

        String titre = p.niveauReussi()
                ? "NIVEAU REUSSI !"
                : "TEMPS ECOULE !";

        c.drawString(x + 100, y + 45, titre, OR);
        c.drawString(x + 95, y + 85,
                "Niveau : " + p.getNiveau().getNumero(), BLANC);
        c.drawString(x + 95, y + 115,
                "Livraisons : " + p.getLivraison().getScore(), BLANC);
        c.drawString(x + 95, y + 145,
                "Pieces : " + p.getPieces(), OR);

        if (p.suivantDisponible()) {
            c.drawRectangle(x + 60, y + 170, 260, 40, OR);
            c.drawString(x + 110, y + 195,
                    "NIVEAU SUIVANT", Color.BLACK);
        }

        c.drawRectangle(x + 60, y + 225, 260, 40, OR);
        c.drawString(x + 130, y + 250,
                "RECOMMENCER", Color.BLACK);
    }


    private void dessinerConfettis(Canvas c, int largeur, int hauteur) {
        double temps = (System.nanoTime() - debutAnimation) / 1_000_000_000.0;

        hasardAnimation.setSeed(42);

        Color[] couleurs = {
                new Color(245, 199, 107),
                new Color(255, 235, 170),
                new Color(118, 195, 145),
                new Color(233, 121, 96)
        };

        for (int i = 0; i < 90; i++) {
            int departX = hasardAnimation.nextInt(Math.max(1, largeur));
            int departY = hasardAnimation.nextInt(Math.max(1, hauteur));
            int vitesse = 35 + hasardAnimation.nextInt(75);
            int taille = 3 + hasardAnimation.nextInt(5);

            int x = (int) (departX + Math.sin(temps * 2 + i) * 18);
            int y = (int) ((departY + temps * vitesse) % hauteur);

            c.drawRectangle(x, y, taille, taille,
                    couleurs[i % couleurs.length]);
        }
    }



    private void dessinerAnimationLivraison(Canvas c, GestionPartie p, int largeur) {
        if (!p.animationLivraisonActive()) {
            return;
        }

        double progression = p.progressionAnimationLivraison();
        int x = largeur / 2 - 90;
        int y = 115 - (int) (progression * 35);

        c.drawRectangle(x - 12, y - 24, 204, 42, PANNEAU);
        c.drawRectangle(x - 12, y - 24, 204, 3, OR);

        c.drawString(x + 25, y, "+1 LIVRAISON !", OR);

        int mouvement = (int) (progression * 30);

        c.drawString(x - 5 - mouvement, y - 12, "*", OR);
        c.drawString(x + 175 + mouvement, y - 12, "*", OR);
        c.drawString(x + 10, y + 12 + mouvement, "*", BLANC);
        c.drawString(x + 160, y + 12 + mouvement, "*", BLANC);
    }


}
