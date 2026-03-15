# Stage 1 : Build
# Utilise Maven + JDK complet pour compiler l'application
FROM maven:3.9-amazoncorretto-17 AS build
WORKDIR /app
COPY pom.xml .
COPY src ./src
RUN mvn package -DskipTests

# Stage 2 : Runtime
# Image legere avec uniquement le JRE (120MB vs 400MB)
FROM amazoncorretto:17-alpine

# Securite : ne pas lancer l'app en root
RUN addgroup -S appgroup && adduser -S appuser -G appgroup

WORKDIR /app
COPY --from=build /app/target/*.jar app.jar

# Changer vers l'utilisateur non-root
USER appuser

EXPOSE 8080

ENTRYPOINT ["java", "-jar", "app.jar"]
