FROM maven:3.9.11-eclipse-temurin-21 AS build
WORKDIR /workspace
COPY pom.xml .
RUN mvn -B dependency:go-offline
COPY src ./src
RUN mvn -B verify

FROM eclipse-temurin:21-jre-jammy
RUN groupadd --system golf && useradd --system --gid golf golf
WORKDIR /app
COPY --from=build --chown=golf:golf /workspace/target/vip-golf-club-1.0.0.jar app.jar
USER golf
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
