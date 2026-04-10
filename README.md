# Puzzle Hub — Taquin & Ronde des Couleurs

Application web de résolution automatique de puzzles par algorithme A*.

## Puzzles

### Taquin (15-puzzle)
Grille 4×4 avec 15 pièces numérotées et une case vide. L'objectif est d'atteindre l'état ordonné `[1…15, 0]` en un minimum de mouvements.

### Ronde des Couleurs
Puzzle circulaire avec N bases (4 à 6). Chaque couleur doit rejoindre sa base correspondante. Difficulté ajustable : Facile / Moyen / Difficile.

## Algorithme

Les deux puzzles sont résolus par **A*** avec une heuristique combinée :

- **Distance de Manhattan** — somme des distances minimales de chaque pièce à sa position cible
- **Conflits Linéaires** — ajoute +2 par paire de pièces dans la bonne ligne/colonne mais dans le mauvais ordre

Cette combinaison est admissible (ne surestime jamais) et réduit de 30 à 40% le nombre de nœuds explorés par rapport à Manhattan seul.

## Architecture

```
Frontend (HTML/CSS/JS)
       ↓
  API REST (Javalin)
       ↓
  Solveur A* (Java)
       ↓
  Modèle Board / RondeBoard
```

| Couche | Technologie | Rôle |
|--------|-------------|------|
| Interface | HTML5 + CSS3 + Vanilla JS | UI interactive, animations pas à pas, mode Enfant/Adulte |
| API REST | Javalin (Java) | Endpoints HTTP, sérialisation JSON |
| Solveur | Java · PriorityQueue + HashMap | AStarSolver & RondeAStarSolver |
| Modèle | Board · GameLogic · RondeBoard | Objets immuables, logique de jeu |

## Endpoints

| Méthode | Route | Description |
|---------|-------|-------------|
| GET | `/api/random-board` | Génère un tableau aléatoire résolvable |
| POST | `/api/solve` | Résout le Taquin, renvoie la séquence de coups |
| POST | `/api/solve-ronde` | Résout la Ronde des Couleurs |

## Lancer le projet

### Avec Docker (recommandé)

```bash
docker compose up --build
```

Application disponible sur [http://localhost:8080](http://localhost:8080)

### Sans Docker

```bash
mvn clean package -DskipTests
java -jar target/*.jar
```

## Stack

- Java 17
- Maven
- Javalin
- HTML / CSS / JavaScript
- Git
- Docker

## Équipe

- Iabouten Mehdi
- Reynier Dorian
- Duchamps Luc

Projet algorithmique 2 — Polytech Nice-Sophia · SI4
