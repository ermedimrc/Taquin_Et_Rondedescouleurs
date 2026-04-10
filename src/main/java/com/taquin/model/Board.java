package com.taquin.model;

import java.util.Arrays;

/**
 * Représente l'état du plateau du Taquin.
 * Immuable pour être utilisé dans les algorithmes de recherche.
 */
public class Board {
    public static final int SIZE = 4;
    private final int[][] grid;
    private int blankRow;
    private int blankCol;

    public Board(int[][] initialGrid) {
        this.grid = new int[SIZE][SIZE];
        for (int r = 0; r < SIZE; r++) {
            for (int c = 0; c < SIZE; c++) {
                this.grid[r][c] = initialGrid[r][c];
                if (this.grid[r][c] == 0) {
                    this.blankRow = r;
                    this.blankCol = c;
                }
            }
        }
    }

    public int[][] getGrid() {
        int[][] copy = new int[SIZE][SIZE];
        for (int i = 0; i < SIZE; i++) {
            copy[i] = grid[i].clone();
        }
        return copy;
    }

    public int getBlankRow() {
        return blankRow;
    }

    public int getBlankCol() {
        return blankCol;
    }

    public Board move(int newRow, int newCol) {
        if (newRow < 0 || newRow >= SIZE || newCol < 0 || newCol >= SIZE) {
            return null;
        }
        int[][] newGrid = getGrid();
        newGrid[blankRow][blankCol] = newGrid[newRow][newCol];
        newGrid[newRow][newCol] = 0;
        return new Board(newGrid);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o)
            return true;
        if (o == null || getClass() != o.getClass())
            return false;
        Board board = (Board) o;
        return Arrays.deepEquals(grid, board.grid);
    }

    @Override
    public int hashCode() {
        return Arrays.deepHashCode(grid);
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        for (int[] row : grid) {
            for (int val : row) {
                sb.append(String.format("%2d ", val));
            }
            sb.append("\n");
        }
        return sb.toString();
    }
}
