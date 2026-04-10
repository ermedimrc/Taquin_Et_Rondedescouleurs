package com.taquin.solver;

/**
 * Variante de l'algorithme A* pour résoudre spécifiquement le puzzle circulaire de La Ronde des Couleurs.
 */
import com.taquin.model.RondeBoard;
import com.taquin.model.RondeGameLogic;

import java.util.*;

public class RondeAStarSolver {

    private static final int MAX_NODES = 500000; // Limite pour éviter l'épuisement de la mémoire

    public static List<RondeBoard> solve(RondeBoard startBoard) {
        PriorityQueue<RondeNode> openSet = new PriorityQueue<>();
        Map<RondeBoard, Integer> closedSet = new HashMap<>();

        RondeNode startNode = new RondeNode(startBoard, null, 0, calculateHeuristic(startBoard));
        openSet.add(startNode);

        int nodesProcessed = 0;
        while (!openSet.isEmpty() && nodesProcessed < MAX_NODES) {
            RondeNode current = openSet.poll();
            RondeBoard currentBoard = current.getBoard();

            if (RondeGameLogic.isGoalState(currentBoard)) {
                return reconstructPath(current);
            }

            if (closedSet.containsKey(currentBoard) && closedSet.get(currentBoard) <= current.getG()) {
                continue;
            }
            closedSet.put(currentBoard, current.getG());
            nodesProcessed++;

            for (RondeBoard nextBoard : RondeGameLogic.getPossibleMoves(currentBoard)) {
                int gScore = current.getG() + 1;

                if (closedSet.containsKey(nextBoard) && gScore >= closedSet.get(nextBoard)) {
                    continue;
                }

                RondeNode nextNode = new RondeNode(nextBoard, current, gScore, calculateHeuristic(nextBoard));
                openSet.add(nextNode);
            }
        }

        return null;
    }

    public static int calculateHeuristic(RondeBoard board) {
        int h = 0;
        List<List<Integer>> bases = board.getBases();
        int n = bases.size();
        for (int b = 0; b < n; b++) {
            for (Integer color : bases.get(b)) {
                int dist1 = Math.abs(b - color);
                int dist2 = n - dist1;
                h += Math.min(dist1, dist2);
            }
        }
        return h;
    }

    private static List<RondeBoard> reconstructPath(RondeNode node) {
        List<RondeBoard> path = new ArrayList<>();
        RondeNode curr = node;
        while (curr != null) {
            path.add(curr.getBoard());
            curr = curr.getParent();
        }
        Collections.reverse(path);
        return path;
    }
}
