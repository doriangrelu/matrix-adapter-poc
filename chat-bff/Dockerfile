# Build from the repository root: docker build -f chat-bff/Dockerfile .
FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /build
COPY pom.xml .
COPY matrix-adapter/pom.xml matrix-adapter/
COPY chat-bff/pom.xml chat-bff/
COPY chat-bff/src chat-bff/src
RUN mvn -B -pl chat-bff -am package -DskipTests

FROM eclipse-temurin:21-jre
WORKDIR /app
COPY --from=build /build/chat-bff/target/chat-bff-*.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
