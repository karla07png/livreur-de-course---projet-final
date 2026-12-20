package JeuLivraison;

public class Camera {

    private int x;
    private int y;

    private static final int HAUTEUR_HUD = 48;

    public void update(Livreur livreur, CarteVille carte,
                       int largeur, int hauteur) {



        x = Math.max(0, Math.min(
                livreur.getX() - largeur / 2,
                carte.getLargeur() - largeur
        ));

        y = Math.max(-HAUTEUR_HUD, Math.min(
                livreur.getY() - (hauteur + HAUTEUR_HUD) / 2,
                Math.max(-HAUTEUR_HUD,
                        carte.getHauteur() - hauteur)
        ));
    }

    public int getX() {
        return x;
    }

    public int getY() {
        return y;
    }
}