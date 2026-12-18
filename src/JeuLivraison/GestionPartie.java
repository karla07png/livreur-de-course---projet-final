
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
    private Chien chien;
    private Voiture[] voitures;
    private Chronometre chrono;

    private boolean capture;
    private boolean enCage;
    private boolean toucheE;
    private boolean niveauReussi;
    private boolean jeuTermine;

    private long derniereMorsure;
    private long dernierMessage;

    private long derniereAnimationLivraison;
    private String message = "";
    private int typeDerniereCollision;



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
        chien = new Chien(
                carte.getLargeur(), carte.getHauteur()
        );

        Niveau niveau = niveaux.getNiveauActuel();

        voitures = FabriqueVoitures.creer(
                carte.getLargeur(),
                carte.getHauteur(),
                niveau.getMultiplicateurVitesse()
        );

        chrono = new Chronometre(niveau.getDureeSecondes());
        collisions.recommencer();

        capture = false;
        enCage = false;
        toucheE = false;
        niveauReussi = false;
        jeuTermine = false;
        derniereMorsure = 0;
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
        gererChien();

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

        boolean ralenti = System.nanoTime() - derniereMorsure
                < 3_000_000_000L;

        livreur.adapterVitesse(pelouse || ralenti);
        livreur.update();

        if (!carte.estAccessible(
                livreur.getX(), livreur.getY(),
                livreur.getWidth(), livreur.getHeight())) {
            livreur.moveTo(x, y);
        }
    }

    private void gererChien() {
        boolean e = clavier.isCapturePressed();

        if (e && !toucheE) {
            int[] cage = carte.trouverCage(livreur);

            if (capture && cage != null) {
                capture = false;
                enCage = true;
                chien.moveTo(cage[0] - 16, cage[1] - 40);
            } else if (!capture && !enCage
                    && chien.estProche(livreur)) {
                capture = true;
            }
        }

        toucheE = e;

        if (!capture && !enCage) {
            chien.poursuivre(livreur, carte, voitures);
        }
    }


    private void livraisonReussie() {

        effets.livraison();
        if (enCage) {
            enCage = false;
            chien.reapparaitre(carte, livreur);
        }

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
        Chien actif = (!capture && !enCage) ? chien : null;

        for (Voiture v : voitures) {
            v.avancer(voitures, actif);

            if (v.toucheLivreur(livreur)) {
                voitureTouche = true;
            }
        }

        boolean morsure = actif != null
                && chien.toucheLivreur(livreur);

        int penalite = collisions.verifierCollisions(
                voitureTouche, morsure
        );



        if (penalite > 0) {
            GestionSons.collision();
            chrono.appliquerPenalite(penalite);
            effets.collision(penalite);

            if (penalite == GestionCollision.PENALITE_CHIEN) {
                derniereMorsure = System.nanoTime();
            }
        }


        if (morsure) {
            chien.reapparaitre(carte, livreur);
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
    public Chien getChien() { return chien; }
    public Voiture[] getVoitures() { return voitures; }
    public Chronometre getChronometre() { return chrono; }
    public Niveau getNiveau() { return niveaux.getNiveauActuel(); }
    public int getPieces() { return recompenses.getPieces(); }
    public boolean chienCapture() { return capture; }
    public boolean chienEnCage() { return enCage; }

    public String getMessage() {
        return System.nanoTime() - dernierMessage < 2_000_000_000L
                ? message : "";
    }


    public int getTypeDerniereCollision() {
        return typeDerniereCollision;
    }

    public boolean effetCollisionActif() {
        return typeDerniereCollision != 0
                && System.nanoTime() - dernierMessage < 300_000_000L;
    }


    public boolean animationLivraisonActive() {
        return derniereAnimationLivraison != 0
                && System.nanoTime() - derniereAnimationLivraison < 1_200_000_000L;
    }

    public double progressionAnimationLivraison() {
        return Math.min(1.0,
                (System.nanoTime() - derniereAnimationLivraison) / 1_200_000_000.0);
    }


}
