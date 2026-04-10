package com.taquin;

/**
 * Point d'entrée principal de l'application.
 * Configure et démarre le serveur web Javalin.
 */
import com.taquin.api.ApiController;
import io.javalin.Javalin;
import io.javalin.http.staticfiles.Location;

public class Main {

    public static void main(String[] args) {
        Javalin app = Javalin.create(config -> {
            config.staticFiles.add("/public", Location.CLASSPATH);
        }).start(8080);

        // Terminaux API
        app.get("/api/random", ApiController::getRandomBoard);
        app.post("/api/solve", ApiController::solveBoard);
        app.post("/api/solve-ronde", ApiController::solveRonde);

        System.out.println("Serveur Taquin démarré sur http://localhost:8080");
    }
}
