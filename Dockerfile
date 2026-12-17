# Stage 1: Build the Java application
FROM maven:3.9-eclipse-temurin-17 AS build

WORKDIR /app

COPY pom.xml .
COPY src ./src


CMD ["java", "-cp", "app.jar", "com.example.GradeCalculator"]
