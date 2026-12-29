# syntax=docker/dockerfile:1
# Un seul Dockerfile pour les 6 services Spring : le service est choisi avec --build-arg SERVICE=...

# Etape 1 : compilation avec Maven
FROM maven:3.9-eclipse-temurin-17 AS build
ARG SERVICE
WORKDIR /src
COPY config-repo config-repo
COPY ${SERVICE} ${SERVICE}
RUN --mount=type=cache,target=/root/.m2,sharing=locked mvn -B -q -f ${SERVICE}/pom.xml package -DskipTests

# Etape 2 : image finale, avec seulement Java et le jar
FROM eclipse-temurin:17-jre-alpine
ARG SERVICE
WORKDIR /app
COPY --from=build /src/${SERVICE}/target/${SERVICE}-0.0.1-SNAPSHOT.jar app.jar
USER nobody
ENTRYPOINT ["java", "-jar", "app.jar"]
