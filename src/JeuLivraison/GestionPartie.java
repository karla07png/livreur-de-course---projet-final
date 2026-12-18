
package JeuLivraison;

import Engine.GamePad;

public class GestionPartie {

    private final GamePad clavier;
    private final GestionNiveaux niveaux = new GestionNiveaux();
    private final GestionRecompense recompenses = new GestionRecompense();
    private final GestionCollision collisions = new GestionCollision();
    private final GestionEffets effets = new GestionEffets();

    private CarteVille carte;
    private Livreur livreur;
    private Livraison livraison;

    private Voiture[] voitures;
    private Chronometre chrono;

    private GestionChien gestionChien;
    private boolean niveauReussi;
    private boolean jeuTermine;

    public GestionPartie(GamePad clavier) {
        this.clavier = clavier;
        nouvellePartie();
    }

    public void nouvellePartie() {
        niveaux.recommencer();
        recompenses.recommencer();
        demarrerNiveau();
        MusiqueFond.demarrer();
    }
    private void demarrerNiveau() {
        carte = new CarteVille();
        livreur = new Livreur(
                clavier, carte.getLargeur(), carte.getHauteur()
        );
        livraison = new Livraison();

        gestionChien = new GestionChien(
                clavier,
                new Chien(carte.getLargeur(), carte.getHauteur())
        );

        Niveau niveau = niveaux.getNiveauActuel();

        voitures = FabriqueVoitures.creer(
                carte.getLargeur(),
                carte.getHauteur(),
                niveau.getMultiplicateurVitesse()
        );

        chrono = new Chronometre(niveau.getDureeSecondes());
        collisions.recommencer();

        niveauReussi = false;
        jeuTermine = false;
        effets.recommencer();



    }
    public boolean suivant() {
        if (!niveauReussi || !niveaux.passerAuSuivant()) {
            return false;
        }

        demarrerNiveau();
        return true;
    }

    public void animerMenu() {
        for (Voiture v : voitures) {
            v.avancer(voitures, null);
        }
    }

    public void update() {
        if (estEnPause()  || pauseManuelle()) return;

        deplacerLivreur();

        gestionChien.update(livreur, carte, voitures);

        int avant = livraison.getScore();
        livraison.update(livreur);

        if (livraison.getScore() > avant) {
            livraisonReussie();
        }

        if (!estEnPause()) {
            gererCollisions();
        }
    }

    private void deplacerLivreur() {
        int x = livreur.getX();
        int y = livreur.getY();

        boolean pelouse = carte.estPelouse(
                x + livreur.getWidth() / 2,
                y + livreur.getHeight() - 1
        );

        boolean ralenti = gestionChien.estRalenti();

        livreur.adapterVitesse(pelouse || ralenti);
        livreur.update();

        if (!carte.estAccessible(
                livreur.getX(), livreur.getY(),
                livreur.getWidth(), livreur.getHeight())) {
            livreur.moveTo(x, y);
        }
    }


    private void livraisonReussie() {

        effets.livraison();
        gestionChien.apresLivraison(carte, livreur);

        if (niveaux.objectifAtteint(livraison.getScore())) {
            niveauReussi = true;
            recompenses.attribuerRecompense(niveaux.getNiveauActuel());
            jeuTermine = !niveaux.existeNiveauSuivant();

            if (jeuTermine) {
                MusiqueFond.arreter();
                GestionSons.victoire();
            } else {
                GestionSons.livraison();
            }
        } else {
            GestionSons.livraison();
            chrono.recommencer(niveaux.getNiveauActuel().getDureeSecondes());
        }
    }



    private void gererCollisions() {
        boolean voitureTouche = false;
        Chien actif = gestionChien.getChienActif();

        for (Voiture v : voitures) {
            v.avancer(voitures, actif);

            if (v.toucheLivreur(livreur)) {
                voitureTouche = true;
            }
        }

        boolean morsure = actif != null
                && actif.toucheLivreur(livreur);

        int penalite = collisions.verifierCollisions(
                voitureTouche, morsure
        );

        if (penalite > 0) {
            GestionSons.collision();
            chrono.appliquerPenalite(penalite);
            effets.collision(penalite);

            if (penalite == GestionCollision.PENALITE_CHIEN) {
                gestionChien.enregistrerMorsure();
            }
        }

        if (morsure) {
            gestionChien.getChien().reapparaitre(carte, livreur);
        }
    }



    public void basculerPause() {
        if (niveauReussi || chrono.estTermine()) {
            return;
        }

        if (chrono.estEnPause()) {
            chrono.reprendre();
        } else {
            chrono.mettreEnPause();
        }
    }

    public boolean pauseManuelle() {
        return chrono.estEnPause();
    }


    public boolean estEnPause() {
        return niveauReussi || chrono.estTermine();
    }

    public boolean niveauReussi() {
        return niveauReussi;
    }

    public boolean jeuTermine() {
        return jeuTermine;
    }

    public boolean suivantDisponible() {
        return niveauReussi && niveaux.existeNiveauSuivant();
    }

    public CarteVille getCarte() { return carte; }
    public Livreur getLivreur() { return livreur; }
    public Livraison getLivraison() { return livraison; }

    public Voiture[] getVoitures() { return voitures; }
    public Chronometre getChronometre() { return chrono; }
    public Niveau getNiveau() { return niveaux.getNiveauActuel(); }
    public int getPieces() { return recompenses.getPieces(); }

    public Chien getChien() { return gestionChien.getChien(); }
    public boolean chienCapture() { return gestionChien.estCapture(); }
    public boolean chienEnCage() { return gestionChien.estEnCage(); }
    public String getMessage() {
        return effets.getMessage();
    }

    public int getTypeDerniereCollision() {
        return effets.getTypeDerniereCollision();
    }

    public boolean effetCollisionActif() {
        return effets.effetCollisionActif();
    }

    public boolean animationLivraisonActive() {
        return effets.animationLivraisonActive();
    }

    public double progressionAnimationLivraison() {
        return effets.progressionAnimationLivraison();
    }
}
