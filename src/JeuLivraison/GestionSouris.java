
package JeuLivraison;

import Engine.GamePad;
import java.awt.Component;
import java.awt.Container;
import java.awt.Window;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.MouseMotionAdapter;

public class GestionSouris {

    public interface Actions {
        boolean menuActif();
        void actionMenu(int action);
        void recommencer();
        void suivant();
        GestionPartie partie();
        int largeur();
        int hauteur();
    }

    private final GamePad clavier;
    private final MenuAccueil menu;
    private final Actions actions;

    public GestionSouris(
            GamePad clavier, MenuAccueil menu, Actions actions) {

        this.clavier = clavier;
        this.menu = menu;
        this.actions = actions;
    }

    public void installer() {
        for (Window w : Window.getWindows()) {
            installerSur(w);
        }
    }

    private void installerSur(Component c) {
        for (var ecouteur : c.getKeyListeners()) {
            if (ecouteur == clavier) {

                c.addMouseMotionListener(
                        new MouseMotionAdapter() {
                            @Override
                            public void mouseMoved(MouseEvent e) {
                                if (actions.menuActif()) {
                                    menu.survoler(
                                            menu.actionClic(
                                                    e.getX(), e.getY(),
                                                    actions.largeur(),
                                                    actions.hauteur()
                                            )
                                    );
                                }
                            }
                        }
                );

                c.addMouseListener(
                        new MouseAdapter() {
                            @Override
                            public void mousePressed(MouseEvent e) {
                                clic(e.getX(), e.getY());
                            }
                        }
                );

                return;
            }
        }

        if (c instanceof Container conteneur) {
            for (Component enfant : conteneur.getComponents()) {
                installerSur(enfant);
            }
        }
    }

    private void clic(int sx, int sy) {
        if (actions.menuActif()) {
            actions.actionMenu(
                    menu.actionClic(
                            sx, sy,
                            actions.largeur(),
                            actions.hauteur()
                    )
            );
            return;
        }

        GestionPartie p = actions.partie();

        if (!p.estEnPause()) return;

        int x = actions.largeur() / 2 - 190;
        int y = actions.hauteur() / 2 - 145;

        if (p.suivantDisponible()
                && dans(sx, sy, x + 60, y + 170, 260, 40)) {
            actions.suivant();
            return;
        }

        if (dans(sx, sy, x + 60, y + 225, 260, 40)) {
            actions.recommencer();
        }
    }

    private boolean dans(
            int sx, int sy, int x, int y, int w, int h) {

        return sx >= x && sx <= x + w
                && sy >= y && sy <= y + h;
    }
}
