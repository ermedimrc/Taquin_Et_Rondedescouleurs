package com.taquin.model;

/**
 * Logique principale pour La Ronde des Couleurs.
 * Fournit les mouvements valides et la vérification des états de victoire.
 */
import java.util.ArrayList;
import java.util.List;

public class RondeGameLogic {

    public static boolean isGoalState(RondeBoard board) {
        List<List<Integer>> bases = board.getBases();
        for (int i = 0; i < bases.size(); i++) {
            for (Integer color : bases.get(i)) {
                if (color != i) {
                    return false;
                }
            }
        }
        return true;
    }

    public static List<RondeBoard> getPossibleMoves(RondeBoard board) {
        List<RondeBoard> possibleMoves = new ArrayList<>();
        List<List<Integer>> bases = board.getBases();
        int n = bases.size();

        for (int i = 0; i < n; i++) {
            List<Integer> fromBase = bases.get(i);
            if (fromBase.isEmpty()) {
                continue;
            }

            for (int e = 0; e < fromBase.size(); e++) {
                // Déterminer les bases adjacentes sur le cercle
                int[] adjacent = new int[] { (i - 1 + n) % n, (i + 1) % n };

                for (int to : adjacent) {
                    List<Integer> toBase = bases.get(to);
                    // Un maximum de 2 blocs par base est autorisé
                    if (toBase.size() < 2) {
                        List<List<Integer>> newBases = new ArrayList<>();
                        for (int j = 0; j < n; j++) {
                            newBases.add(new ArrayList<>(bases.get(j)));
                        }

                        // Déplacer l'élément e du bloc i vers le bloc 'to'
                        Integer block = newBases.get(i).remove(e);
                        newBases.get(to).add(block);

                        possibleMoves.add(new RondeBoard(newBases));
                    }
                }
            }
        }

        return possibleMoves;
    }
}
