package JeuLivraison;

import Engine.Canvas;
import java.awt.*;
import java.awt.image.BufferedImage;

public class MenuAccueil {

    private BufferedImage interfaceMenu;
    private volatile boolean instructions = false;
    private volatile int boutonSurvole = 0;
    private int dernierSurvol = -1;

    public void dessiner(Canvas canvas, int largeur, int hauteur) {

        if (interfaceMenu == null
                || interfaceMenu.getWidth() != largeur
                || interfaceMenu.getHeight() != hauteur
                || dernierSurvol != boutonSurvole)
        {
            dernierSurvol = boutonSurvole;
            creerInterface(largeur, hauteur);
        }

        canvas.drawImage(interfaceMenu, 0, 0);
    }

    private void creerInterface(int largeur, int hauteur) {

        interfaceMenu = new BufferedImage(
                largeur, hauteur,
                BufferedImage.TYPE_INT_ARGB);

        Graphics2D g = interfaceMenu.createGraphics();

        g.setRenderingHint(
                RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON);

        g.setPaint(new GradientPaint(
                0, 0, new Color(16, 28, 37, 255),
                largeur * 0.85f, 0,
                new Color(16, 28, 37, 0)));

        g.fillRect(0, 0, largeur, hauteur);

        double echelle = Math.min(
                largeur / 960.0, hauteur / 540.0);

        g.scale(echelle, echelle);

        if (instructions) {
            dessinerInstructions(g);
            g.dispose();
            return;
        }

        g.setColor(new Color(245, 198, 80));
        g.setFont(new Font("SansSerif", Font.BOLD, 14));
        g.drawString("MISSION LIVRAISON", 40, 65);

        g.setFont(new Font("SansSerif",
                Font.BOLD | Font.ITALIC, 48));

        g.setColor(Color.WHITE);
        g.drawString("LIVREUR", 40, 125);

        g.setColor(new Color(245, 198, 80));
        g.drawString("DE COURSE", 40, 180);

        g.setFont(new Font("SansSerif", Font.PLAIN, 16));
        g.setColor(Color.LIGHT_GRAY);
        g.drawString("Une ville. Des obstacles. 60 secondes.",
                40, 220);

        dessinerBouton(g, "JOUER", 260, true);
        dessinerBouton(g, "INSTRUCTIONS", 330, false);
        dessinerBouton(g, "QUITTER", 400, false);

        g.dispose();
    }

    private void dessinerBouton(Graphics2D g,
                                String texte,
                                int y,
                                boolean principal) {

        g.setColor(principal
                ? new Color(245, 198, 80)
                : new Color(38, 55, 66));

        int numero = switch (texte) {
            case "JOUER" -> 1;
            case "INSTRUCTIONS" -> 2;
            case "QUITTER" -> 3;
            case "RETOUR" -> 4;
            default -> 0;
        };

        if (dernierSurvol == numero) {
            g.setColor(g.getColor().brighter());
        }

        g.fillRoundRect(40, y, 340, 50, 8, 8);

        g.setColor(principal ? Color.BLACK : Color.WHITE);
        g.setFont(new Font("SansSerif", Font.BOLD, 18));
        g.drawString(texte, 65, y + 32);
    }

    public int actionClic(int x, int y, int largeur, int hauteur) {

        double echelle = Math.min(
                largeur / 960.0, hauteur / 540.0);

        double px = x / echelle;
        double py = y / echelle;

        if (instructions) {
            if (px >= 40 && px <= 380
                    && py >= 400 && py <= 450) {
                return 4;
            }

            return 0;
        }

        if (px >= 40 && px <= 380) {

            if (py >= 260 && py <= 310) return 1;
            if (py >= 330 && py <= 380) return 2;
            if (py >= 400 && py <= 450) return 3;
        }

        return 0;
    }

    public void afficherInstructions(boolean afficher) {
        instructions = afficher;
        interfaceMenu = null;
    }

    private void dessinerInstructions(Graphics2D g) {

        g.setColor(new Color(16, 28, 37, 230));
        g.fillRoundRect(20, 30, 420, 445, 20, 20);

        g.setColor(new Color(245, 198, 80));
        g.setFont(new Font("SansSerif", Font.BOLD, 36));
        g.drawString("COMMENT JOUER ?", 40, 90);

        g.setColor(Color.WHITE);
        g.setFont(new Font("SansSerif", Font.PLAIN, 18));

        g.drawString("Fleches : deplacer le livreur", 40, 150);
        g.drawString("E : capturer ou enfermer le chien", 40, 185);
        g.drawString("P : pause / reprendre", 40, 220);
        g.drawString("M : activer / couper la musique", 40, 255);
        g.drawString("Atteindre la destination jaune", 40, 290);
        g.drawString("Accident : -10 secondes", 40, 325);
        g.drawString("Morsure : -5 secondes", 40, 360);

        dessinerBouton(g, "RETOUR", 400, true);
    }

    public void survoler(int bouton) {
        boutonSurvole = bouton;
    }
}