# syntax=docker/dockerfile:1
# Multi-stage build for the Spring Boot backend.
# Works on Railway, Render, Fly.io, Koyeb and any Docker host.

FROM eclipse-temurin:21-jdk AS build
WORKDIR /app

# Cache Maven dependencies first
COPY .mvn .mvn
COPY mvnw pom.xml ./
RUN chmod +x mvnw && ./mvnw -q -DskipTests dependency:go-offline

# Build the application
COPY src src
RUN ./mvnw -q -DskipTests package

FROM eclipse-temurin:21-jre
WORKDIR /app
COPY --from=build /app/target/*.jar app.jar

# Cloud platforms usually provide PORT; application.properties reads it.
ENV PORT=8080
EXPOSE 8080

ENTRYPOINT ["java", "-jar", "/app/app.jar"]
