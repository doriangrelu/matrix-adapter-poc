# Build from the repository root: docker build -f matrix-adapter/Dockerfile .
FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /build
COPY pom.xml .
COPY matrix-adapter/pom.xml matrix-adapter/
COPY chat-bff/pom.xml chat-bff/
COPY matrix-adapter/src matrix-adapter/src
RUN mvn -B -pl matrix-adapter -am package -DskipTests

FROM eclipse-temurin:21-jre
WORKDIR /app
COPY --from=build /build/matrix-adapter/target/matrix-adapter-*.jar app.jar
EXPOSE 8081
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
