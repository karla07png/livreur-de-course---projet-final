
package JeuLivraison;

import java.util.HashSet;
import java.util.Set;

public class GestionRecompense {
    private int pieces = 0;
    private final Set<Integer> niveauxRecompenses =
            new HashSet<>();

    public void attribuerRecompense(Niveau niveau) {
        if (niveauxRecompenses.add(niveau.getNumero())) {
            pieces += niveau.getRecompensePieces();
        }
    }

    public int getPieces() {
        return pieces;
    }

    public boolean depenserPieces(int montant) {
        if (montant <= 0 || montant > pieces) {
            return false;
        }
        pieces -= montant;
        return true;
    }

    public void recommencer() {
        pieces = 0;
        niveauxRecompenses.clear();
    }
}

