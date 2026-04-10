package com.taquin.solver;

import com.taquin.model.Board;

/**
 * Représente un nœud dans l'arbre de recherche A*.
 * Stocke l'état du plateau, le score g (coût depuis le début) et le score h
 * (coût estimé vers le but).
 */
public class Node implements Comparable<Node> {
    private final Board board;
    private final Node parent;
    private final int g; // Coût depuis le début
    private final int h; // Coût estimé vers le but
    private final int f; // f = g + h

    public Node(Board board, Node parent, int g, int h) {
        this.board = board;
        this.parent = parent;
        this.g = g;
        this.h = h;
        this.f = g + h;
    }

    public Board getBoard() {
        return board;
    }

    public Node getParent() {
        return parent;
    }

    public int getG() {
        return g;
    }

    public int getH() {
        return h;
    }

    public int getF() {
        return f;
    }

    @Override
    public int compareTo(Node other) {
        if (this.f != other.f) {
            return Integer.compare(this.f, other.f);
        }
        // Départage en utilisant h (plus bas est mieux)
        return Integer.compare(this.h, other.h);
    }
}
