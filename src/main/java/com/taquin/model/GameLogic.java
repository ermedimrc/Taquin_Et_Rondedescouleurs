package com.taquin.model;

import java.util.ArrayList;
import java.util.List;

/**
 * Logique pour le Taquin (15-puzzle).
 * Inclut la validation de la résolubilité et la génération de mouvements.
 */
public class GameLogic {

    public static final Board GOAL_STATE;

    static {
        int[][] goal = new int[Board.SIZE][Board.SIZE];
        int count = 1;
        for (int r = 0; r < Board.SIZE; r++) {
            for (int c = 0; c < Board.SIZE; c++) {
                goal[r][c] = count % 16;
                count++;
            }
        }
        GOAL_STATE = new Board(goal);
    }

    /**
     * Un plateau de Taquin est résoluble si :
     * N=4 (pair), la distance de la ligne de la case vide par rapport au bas
     * et le nombre d'inversions ont une parité comme suit :
     * - Case vide sur une ligne paire (depuis le bas) -> inversions impaires.
     * - Case vide sur une ligne impaire (depuis le bas) -> inversions paires.
     */
    public static boolean isSolvable(Board board) {
        int[] flat = flatten(board.getGrid());
        int inversions = countInversions(flat);
        int blankRowFromBottom = Board.SIZE - board.getBlankRow();

        if (blankRowFromBottom % 2 == 0) { // Ligne paire depuis le bas
            return inversions % 2 != 0;
        } else { // Ligne impaire depuis le bas
            return inversions % 2 == 0;
        }
    }

    private static int countInversions(int[] flat) {
        int count = 0;
        for (int i = 0; i < flat.length; i++) {
            for (int j = i + 1; j < flat.length; j++) {
                if (flat[i] != 0 && flat[j] != 0 && flat[i] > flat[j]) {
                    count++;
                }
            }
        }
        return count;
    }

    private static int[] flatten(int[][] grid) {
        int[] flat = new int[Board.SIZE * Board.SIZE];
        int k = 0;
        for (int[] row : grid) {
            for (int val : row) {
                flat[k++] = val;
            }
        }
        return flat;
    }

    public static List<Board> getPossibleMoves(Board board) {
        List<Board> moves = new ArrayList<>();
        int r = board.getBlankRow();
        int c = board.getBlankCol();

        int[][] dirs = { { -1, 0 }, { 1, 0 }, { 0, -1 }, { 0, 1 } };
        for (int[] d : dirs) {
            Board next = board.move(r + d[0], c + d[1]);
            if (next != null)
                moves.add(next);
        }
        return moves;
    }

    public static Board generateSolvableBoard() {
        Board current = GOAL_STATE;
        java.util.Random rnd = new java.util.Random();
        Board prev = null;

        // Un mélange par marche aléatoire de 80 coups garantit que le puzzle est
        // résoluble
        // et qu'il n'est pas trop complexe pour que l'algorithme A* dépasse la limite
        // de 5M de nœuds.
        for (int i = 0; i < 80; i++) {
            List<Board> moves = getPossibleMoves(current);
            // Éviter de revenir immédiatement en arrière
            if (prev != null && moves.size() > 1) {
                moves.remove(prev);
            }
            prev = current;
            current = moves.get(rnd.nextInt(moves.size()));
        }
        return current;
    }
}
