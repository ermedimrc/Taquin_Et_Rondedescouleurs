FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /app

# Copier le pom.xml et télécharger les dépendances
COPY pom.xml .
RUN mvn dependency:go-offline -B

# Copier le code source et construire l'application
COPY src ./src
RUN mvn clean package dependency:copy-dependencies -B -DskipTests

# Étape 2 : créer une image d'exécution minimale
FROM eclipse-temurin:17-jre-jammy
WORKDIR /app

# Copier les classes compilées et les dépendances depuis l'étape de build
COPY --from=build /app/target/classes ./classes
COPY --from=build /app/target/dependency ./dependency

# Exposer le port standard de Javalin (en supposant qu'il fonctionne sur 8080)
EXPOSE 8080

# Exécuter l'application
CMD ["java", "-cp", "classes:dependency/*", "com.taquin.Main"]
