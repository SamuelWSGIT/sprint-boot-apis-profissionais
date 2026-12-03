# Build reprodutível usando o Java 25 instalado no dispositivo.
FROM maven:3.9.12-eclipse-temurin-25-alpine AS build
WORKDIR /workspace
COPY pom.xml .
RUN mvn -B -q dependency:go-offline
COPY src ./src
RUN mvn -B -q test package -DskipTests=false

# Imagem final contém somente a JVM e o jar executável.
FROM eclipse-temurin:25-jre-alpine
RUN addgroup -S hermex && adduser -S hermex -G hermex
WORKDIR /app
COPY --from=build /workspace/target/hermex-api-1.0.0.jar app.jar
USER hermex
EXPOSE 8080
ENTRYPOINT ["java", "-XX:MaxRAMPercentage=75.0", "-jar", "/app/app.jar"]
