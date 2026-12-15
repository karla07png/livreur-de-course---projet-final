
package JeuLivraison;

import java.util.ArrayList;
import java.util.List;

public class GestionNiveaux {
    private final List<Niveau> niveaux = new ArrayList<>();
    private int indexActuel = 0;

    public GestionNiveaux() {
        niveaux.add(new Niveau(1, 3, 60, 100, 1.0));
        niveaux.add(new Niveau(2, 5, 55, 200, 1.3));
        niveaux.add(new Niveau(3, 8, 45, 350, 1.6));
    }

    public Niveau getNiveauActuel() {
        return niveaux.get(indexActuel);
    }

    public boolean objectifAtteint(int livraisons) {
        return livraisons >= getNiveauActuel()
                .getObjectifLivraisons();
    }

    public boolean existeNiveauSuivant() {
        return indexActuel + 1 < niveaux.size();
    }

    public boolean passerAuSuivant() {
        if (!existeNiveauSuivant()) {
            return false;
        }
        indexActuel++;
        return true;
    }

    public void recommencer() {
        indexActuel = 0;
    }

    public void ajouterNiveau(Niveau niveau) {
        niveaux.add(niveau);
    }
}
