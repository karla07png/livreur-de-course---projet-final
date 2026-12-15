
package JeuLivraison;

import Engine.Canvas;

import java.awt.Color;

public class AffichageHUD {

    private static final Color OR = new Color(245, 198, 80);
    private static final Color FOND = new Color(16, 28, 37);
    private static final Color PANNEAU = new Color(38, 55, 66);

    public void dessiner(
            Canvas c, GestionPartie p, int largeur, int hauteur) {

        c.drawRectangle(0, 0, largeur, 76, FOND);
        c.drawString(15, 22, "MISSION LIVRAISON", OR);
        c.drawString(
                15, 43, "Fleches : bouger | E : chien", Color.WHITE
        );

        c.drawString(
                15, 65,
                "Niveau " + p.getNiveau().getNumero()
                        + " | Objectif : "
                        + p.getLivraison().getScore() + "/"
                        + p.getNiveau().getObjectifLivraisons(),
                Color.WHITE
        );

        dessinerScore(c, p, largeur);
        dessinerTemps(c, p, largeur);

        if (!p.getMessage().isEmpty()) {
            dessinerMessage(c, p.getMessage(), largeur);
        }
    }

    private void dessinerScore(
            Canvas c, GestionPartie p, int largeur) {

        int x = largeur / 2 - 75;
        c.drawRectangle(x, 5, 150, 65, PANNEAU);
        c.drawString(x + 20, 22, "LIVRAISONS", Color.WHITE);
        c.drawString(
                x + 60, 42, "" + p.getLivraison().getScore(), OR
        );
        c.drawString(
                x + 20, 62, "Pieces : " + p.getPieces(), OR
        );
    }

    private void dessinerTemps(
            Canvas c, GestionPartie p, int largeur) {

        int x = largeur - 170;
        int t = p.getChronometre().getTempsRestant();
        Color couleur = t <= 10 ? Color.RED : OR;

        c.drawRectangle(x, 5, 155, 65, PANNEAU);
        c.drawString(
                x + 15, 20, "TEMPS RESTANT", Color.WHITE
        );
        c.drawString(
                x + 55, 40,
                String.format("%02d:%02d", t / 60, t % 60),
                couleur
        );

        c.drawRectangle(x + 10, 52, 135, 5, Color.GRAY);

        int barre = 135 * t / p.getChronometre().getDuree();

        if (barre > 0) {
            c.drawRectangle(
                    x + 10, 52, barre, 5, couleur
            );
        }
    }

    private void dessinerMessage(
            Canvas c, String message, int largeur) {

        int x = largeur / 2 - 140;

        c.drawRectangle(
                x, 90, 280, 65, new Color(180, 35, 35)
        );
        c.drawRectangle(
                x + 3, 93, 274, 59, new Color(65, 20, 20)
        );

        c.drawString(
                x + 20, 115, "PENALITE DE TEMPS", Color.WHITE
        );
        c.drawString(
                x + 20, 140, message, new Color(255, 210, 100)
        );
    }

    public void dessinerFin(
            Canvas c, GestionPartie p, int largeur, int hauteur) {

        int x = largeur / 2 - 190;
        int y = hauteur / 2 - 145;

        c.drawRectangle(
                0, 0, largeur, hauteur,
                new Color(0, 0, 0, 180)
        );
        c.drawRectangle(x, y, 380, 290, OR);
        c.drawRectangle(
                x + 3, y + 3, 374, 284,
                new Color(32, 42, 52)
        );

        String titre = p.jeuTermine()
                ? "JEU TERMINE !"
                : p.niveauReussi()
                ? "NIVEAU REUSSI !"
                : "TEMPS ECOULE !";

        c.drawString(x + 100, y + 45, titre, OR);
        c.drawString(
                x + 95, y + 85,
                "Niveau : " + p.getNiveau().getNumero(),
                Color.WHITE
        );
        c.drawString(
                x + 95, y + 115,
                "Livraisons : " + p.getLivraison().getScore(),
                Color.WHITE
        );
        c.drawString(
                x + 95, y + 145,
                "Pieces : " + p.getPieces(), OR
        );

        if (p.suivantDisponible()) {
            c.drawRectangle(
                    x + 60, y + 170, 260, 40, OR
            );
            c.drawString(
                    x + 110, y + 195,
                    "NIVEAU SUIVANT", Color.BLACK
            );
        }

        c.drawRectangle(
                x + 60, y + 225, 260, 40, OR
        );
        c.drawString(
                x + 130, y + 250,
                "RECOMMENCER", Color.BLACK
        );
    }
}



