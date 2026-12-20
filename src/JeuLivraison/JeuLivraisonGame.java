
package JeuLivraison;

import Engine.Canvas;
import Engine.Game;
import Engine.GamePad;
import java.awt.Color;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;

public class JeuLivraisonGame extends Game {

    private GamePad clavier;
    private GestionPartie partie;

    private final MenuAccueil menu = new MenuAccueil();
    private final AffichageHUD affichage = new AffichageHUD();

    private boolean menuActif = true;
    private boolean musiqueActive = true;
    private volatile int actionMenu;
    private volatile int actionFin;

    @Override
    public void initialize() {
        clavier = new GamePad();
        addKeyListener(clavier);


        addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_P && !e.isActionKey()) {
                    if (!menuActif) {
                        partie.basculerPause();
                    }
                }

                if (e.getKeyCode() == KeyEvent.VK_M) {
                    if (musiqueActive) {
                        MusiqueFond.arreter();
                    } else {
                        MusiqueFond.demarrer();
                    }

                    musiqueActive = !musiqueActive;
                }
            }
        });


        partie = new GestionPartie(clavier);
        MusiqueFond.demarrer();

        new GestionSouris(
                clavier, menu, new GestionSouris.Actions() {

            public boolean menuActif() {
                return JeuLivraisonGame.this.menuActif;
            }

            public void actionMenu(int action) {
                JeuLivraisonGame.this.actionMenu = action;
            }

            public void recommencer() {
                actionFin = 1;
            }

            public void suivant() {
                actionFin = 2;
            }

            public GestionPartie partie() {
                return JeuLivraisonGame.this.partie;
            }

            public int largeur() {
                return getWidth();
            }

            public int hauteur() {
                return getHeight();
            }
        }
        ).installer();
    }

    @Override
    public void update() {
        if (clavier.isQuitPressed()) {
            GestionSons.arreter();
            stop();
            return;
        }

        if (menuActif) {
            gererMenu();
            return;
        }

        if (actionFin != 0) {
            int action = actionFin;
            actionFin = 0;

            if (action == 1) {
                partie.nouvellePartie();
            } else if (action == 2) {
                partie.suivant();
            }
        }

        partie.update();
    }

    private void gererMenu() {
        partie.animerMenu();

        int action = actionMenu;
        actionMenu = 0;

        if (action == 1) {
            MusiqueFond.demarrer();
            partie.nouvellePartie();
            menuActif = false;
        } else if (action == 2) {
            menu.afficherInstructions(true);
        } else if (action == 4) {
            menu.afficherInstructions(false);
        } else if (action == 3) {
            stop();
        }
    }

    @Override
    public void drawOnBuffer(Canvas canvas) {
        if (menuActif) {
            dessinerMenu(canvas);
            return;
        }

        dessinerPartie(canvas);
    }

    private void dessinerMenu(Canvas canvas) {
        partie.getCarte().dessiner(canvas, 0, 0);

        for (Voiture v : partie.getVoitures()) {
            v.dessiner(canvas, 0, 0);
        }

        menu.dessiner(
                canvas, getWidth(), getHeight()
        );
    }

    private void dessinerPartie(Canvas canvas) {
        CarteVille carte = partie.getCarte();
        Livreur livreur = partie.getLivreur();

        int cameraX = Math.max(
                0, Math.min(
                        livreur.getX() - getWidth() / 2,
                        Math.max(0, carte.getLargeur() - getWidth())
                )
        );

        int hauteurHUD = 48;

        int cameraY = Math.max(
                -hauteurHUD, Math.min(
                        livreur.getY() - (getHeight() + hauteurHUD) / 2,
                        Math.max(-hauteurHUD,
                                carte.getHauteur() - getHeight())
                )
        );

        canvas.drawRectangle(
                0, 0, getWidth(), getHeight(),
                new Color(50, 120, 85)
        );

        carte.dessiner(canvas, cameraX, cameraY);

        for (Voiture v : partie.getVoitures()) {
            v.dessiner(canvas, cameraX, cameraY);
        }

        livreur.dessiner(canvas, cameraX, cameraY);

        partie.getLivraison().dessiner(
                canvas, livreur, cameraX, cameraY
        );

        dessinerChien(canvas, cameraX, cameraY);

        affichage.dessiner(canvas, partie, getWidth(), getHeight());

        if (partie.effetCollisionActif()) {
            Color couleur = partie.getTypeDerniereCollision()
                    == GestionCollision.PENALITE_VOITURE
                    ? new Color(255, 45, 45, 90)
                    : new Color(255, 150, 40, 90);

            canvas.drawRectangle(
                    0, 0, getWidth(), getHeight(), couleur
            );
        }

        partie.getLivraison().dessinerDirection(canvas, livreur);

        if (partie.estEnPause()) {
            affichage.dessinerFin(
                    canvas, partie, getWidth(), getHeight()
            );
        }



        if (partie.pauseManuelle()) {
            canvas.drawRectangle(
                    0, 0, getWidth(), getHeight(),
                    new Color(0, 0, 0, 170)
            );

            canvas.drawRectangle(
                    getWidth() / 2 - 170,
                    getHeight() / 2 - 65,
                    340, 130,
                    new Color(32, 53, 47)
            );

            canvas.drawString(
                    getWidth() / 2 - 30,
                    getHeight() / 2 - 15,
                    "PAUSE",
                    Color.WHITE
            );

            canvas.drawString(
                    getWidth() / 2 - 110,
                    getHeight() / 2 + 25,
                    "Appuie sur P pour reprendre",
                    new Color(245, 199, 107)
            );
        }

    }

    private void dessinerChien(
            Canvas canvas, int cameraX, int cameraY) {

        Chien chien = partie.getChien();
        Livreur livreur = partie.getLivreur();

        if (partie.chienEnCage()) {
            chien.dessinerImmobile(
                    canvas,
                    chien.getX() - cameraX,
                    chien.getY() - cameraY
            );
        } else if (partie.chienCapture()) {
            chien.dessinerImmobile(
                    canvas,
                    livreur.getX() + livreur.getWidth()
                            - 16 - cameraX,
                    livreur.getY() + livreur.getHeight()
                            - 64 - cameraY
            );
        } else {
            chien.dessiner(canvas, cameraX, cameraY);
        }
    }
}
