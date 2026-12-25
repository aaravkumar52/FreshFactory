# Stage 1: Build Ktor Server Jar
FROM eclipse-temurin:17-jdk-alpine AS build
WORKDIR /app
COPY . .
RUN chmod +x gradlew
RUN ./gradlew :server:assemble --no-daemon

# Stage 2: Minimal Runtime Image
FROM eclipse-temurin:17-jre-alpine
WORKDIR /app
COPY --from=build /app/server/build/libs/*.jar /app/freshfactory-server.jar

EXPOSE 8081

CMD ["java", "-jar", "/app/freshfactory-server.jar"]
