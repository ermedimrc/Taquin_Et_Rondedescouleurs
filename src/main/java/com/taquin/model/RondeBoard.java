package com.taquin.model;

/**
 * Modèle de données pour le puzzle La Ronde des Couleurs.
 * Gère l'état et la configuration circulaire des briques.
 */
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class RondeBoard {

    // Représente les bases circulaires. Chaque base est une liste d'entiers (couleurs/briques). Longueur maximale de 2.
    private final List<List<Integer>> bases;

    public RondeBoard(List<List<Integer>> bases) {
        this.bases = new ArrayList<>();
        // Copie profonde des listes
        for (List<Integer> base : bases) {
            this.bases.add(new ArrayList<>(base));
        }
    }

    public List<List<Integer>> getBases() {
        return bases;
    }

    public int getDifficulty() {
        return bases.size();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        RondeBoard that = (RondeBoard) o;
        return Objects.equals(bases, that.bases);
    }

    @Override
    public int hashCode() {
        return Objects.hash(bases);
    }

    @Override
    public String toString() {
        return "RondeBoard{" +
                "bases=" + bases +
                '}';
    }
}
