package com.taquin.api;

/**
 * Contrôleur pour l'API REST.
 * Gère les requêtes liées à la génération et à la résolution des puzzles.
 */
import com.taquin.model.Board;
import com.taquin.model.GameLogic;
import com.taquin.solver.AStarSolver;
import com.taquin.model.RondeBoard;
import com.taquin.solver.RondeAStarSolver;
import io.javalin.http.Context;
import java.util.List;
import java.util.stream.Collectors;

public class ApiController {

    public static void getRandomBoard(Context ctx) {
        Board board = GameLogic.generateSolvableBoard();
        ctx.json(new BoardResponse(board.getGrid()));
    }

    public static void solveBoard(Context ctx) {
        BoardRequest request = ctx.bodyAsClass(BoardRequest.class);
        Board startBoard = new Board(request.grid);

        if (!GameLogic.isSolvable(startBoard)) {
            ctx.status(400).result("Unsolvable puzzle");
            return;
        }

        List<Board> solution = AStarSolver.solve(startBoard);

        if (solution == null) {
            ctx.status(500).result("Puzzle too complex for the current limit");
            return;
        }

        List<int[][]> steps = solution.stream()
                .map(Board::getGrid)
                .collect(Collectors.toList());

        ctx.json(steps);
    }

    public static void solveRonde(Context ctx) {
        RondeRequest request = ctx.bodyAsClass(RondeRequest.class);
        RondeBoard startBoard = new RondeBoard(request.bases);

        List<RondeBoard> solution = RondeAStarSolver.solve(startBoard);

        if (solution == null) {
            ctx.status(500).result("Puzzle too complex for the current limit");
            return;
        }

        List<List<List<Integer>>> steps = solution.stream()
                .map(RondeBoard::getBases)
                .collect(Collectors.toList());

        ctx.json(steps);
    }

    // DTOs pour la communication JSON
    public static class BoardResponse {
        public int[][] grid;

        public BoardResponse(int[][] grid) {
            this.grid = grid;
        }
    }

    public static class BoardRequest {
        public int[][] grid;
    }

    public static class RondeRequest {
        public List<List<Integer>> bases;
    }
}
