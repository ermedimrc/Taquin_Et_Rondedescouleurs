package com.taquin.solver;

/**
 * Structure de nœud pour l'algorithme de recherche A* adapté à La Ronde des Couleurs.
 */
import com.taquin.model.RondeBoard;

public class RondeNode implements Comparable<RondeNode> {
    private final RondeBoard board;
    private final RondeNode parent;
    private final int g;
    private final int h;

    public RondeNode(RondeBoard board, RondeNode parent, int g, int h) {
        this.board = board;
        this.parent = parent;
        this.g = g;
        this.h = h;
    }

    public RondeBoard getBoard() { return board; }
    public RondeNode getParent() { return parent; }
    public int getG() { return g; }
    public int getH() { return h; }
    public int getF() { return g + h; }

    @Override
    public int compareTo(RondeNode other) {
        return Integer.compare(this.getF(), other.getF());
    }
}
