package com.taquin.solver;

/**
 * Implémentation de l'algorithme A* pour résoudre le Taquin (15-puzzle).
 */
import com.taquin.model.Board;
import com.taquin.model.GameLogic;

import java.util.*;

public class AStarSolver {

    private static final int MAX_NODES = 5000000; // Limite pour éviter l'épuisement de la mémoire

    public static List<Board> solve(Board startBoard) {
        PriorityQueue<Node> openSet = new PriorityQueue<>();
        Map<Board, Integer> closedSet = new HashMap<>();

        Node startNode = new Node(startBoard, null, 0, calculateHeuristic(startBoard));
        openSet.add(startNode);

        int nodesProcessed = 0;
        while (!openSet.isEmpty() && nodesProcessed < MAX_NODES) {
            Node current = openSet.poll();
            Board currentBoard = current.getBoard();

            if (currentBoard.equals(GameLogic.GOAL_STATE)) {
                return reconstructPath(current);
            }

            if (closedSet.containsKey(currentBoard) && closedSet.get(currentBoard) <= current.getG()) {
                continue;
            }
            closedSet.put(currentBoard, current.getG());
            nodesProcessed++;

            for (Board nextBoard : GameLogic.getPossibleMoves(currentBoard)) {
                int gScore = current.getG() + 1;

                if (closedSet.containsKey(nextBoard) && gScore >= closedSet.get(nextBoard)) {
                    continue;
                }

                Node nextNode = new Node(nextBoard, current, gScore, calculateHeuristic(nextBoard));
                openSet.add(nextNode);
            }
        }

        return null;
    }

    private static int calculateHeuristic(Board board) {
        return calculateManhattan(board) + calculateLinearConflict(board);
    }

    private static int calculateManhattan(Board board) {
        int distance = 0;
        int[][] grid = board.getGrid();
        for (int r = 0; r < Board.SIZE; r++) {
            for (int c = 0; c < Board.SIZE; c++) {
                int val = grid[r][c];
                if (val != 0) {
                    int targetR = (val - 1) / Board.SIZE;
                    int targetC = (val - 1) % Board.SIZE;
                    distance += Math.abs(r - targetR) + Math.abs(c - targetC);
                }
            }
        }
        return distance;
    }

    private static int calculateLinearConflict(Board board) {
        int conflict = 0;
        int[][] grid = board.getGrid();

        // Conflits de lignes
        for (int r = 0; r < Board.SIZE; r++) {
            for (int c1 = 0; c1 < Board.SIZE; c1++) {
                for (int c2 = c1 + 1; c2 < Board.SIZE; c2++) {
                    int v1 = grid[r][c1];
                    int v2 = grid[r][c2];
                    if (v1 != 0 && v2 != 0) {
                        int tR1 = (v1 - 1) / Board.SIZE;
                        int tR2 = (v2 - 1) / Board.SIZE;
                        int tC1 = (v1 - 1) % Board.SIZE;
                        int tC2 = (v2 - 1) % Board.SIZE;

                        if (tR1 == r && tR2 == r && tC1 > tC2) {
                            conflict += 2;
                        }
                    }
                }
            }
        }

        // Conflits de colonnes
        for (int c = 0; c < Board.SIZE; c++) {
            for (int r1 = 0; r1 < Board.SIZE; r1++) {
                for (int r2 = r1 + 1; r2 < Board.SIZE; r2++) {
                    int v1 = grid[r1][c];
                    int v2 = grid[r2][c];
                    if (v1 != 0 && v2 != 0) {
                        int tC1 = (v1 - 1) % Board.SIZE;
                        int tC2 = (v2 - 1) % Board.SIZE;
                        int tR1 = (v1 - 1) / Board.SIZE;
                        int tR2 = (v2 - 1) / Board.SIZE;

                        if (tC1 == c && tC2 == c && tR1 > tR2) {
                            conflict += 2;
                        }
                    }
                }
            }
        }

        return conflict;
    }

    private static List<Board> reconstructPath(Node node) {
        List<Board> path = new ArrayList<>();
        Node curr = node;
        while (curr != null) {
            path.add(curr.getBoard());
            curr = curr.getParent();
        }
        Collections.reverse(path);
        return path;
    }
}
