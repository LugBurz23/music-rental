# Этап 1: сборка fat-jar
FROM gradle:8.14.3-jdk21-alpine AS build
WORKDIR /app
COPY server/ .
RUN gradle buildFatJar --no-daemon

# Этап 2: запуск
FROM eclipse-temurin:21-jre-alpine
WORKDIR /app
COPY --from=build /app/build/libs/*-all.jar app.jar
ENV PORT=8080
EXPOSE 8080
CMD ["java", "-jar", "app.jar"]