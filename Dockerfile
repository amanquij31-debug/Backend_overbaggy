# Para desplegar en Render (Web Service -> Runtime: Docker). Java 21 como en el pom.xml.
FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /app
COPY pom.xml .
RUN mvn -q -B dependency:go-offline
COPY src ./src
RUN mvn -q -B -DskipTests package

FROM eclipse-temurin:21-jre
WORKDIR /app
COPY --from=build /app/target/*.jar app.jar
# Perfil prod: exige DB_URL, DB_USER, DB_PASSWORD, JWT_SECRET, APP_ADMIN_PASSWORD y APP_CORS_ORIGINS.
ENV SPRING_PROFILES_ACTIVE=prod
# El puerto lo toma application.properties (server.port=${PORT:8080}). Memoria acotada para planes gratis (512 MB).
ENTRYPOINT ["java", "-XX:MaxRAMPercentage=70", "-jar", "app.jar"]
