# Build stage
FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /app

COPY pom.xml .
COPY common/pom.xml common/
COPY core/pom.xml core/
COPY auth/pom.xml auth/
COPY tntt/pom.xml tntt/
COPY application/pom.xml application/

RUN mvn -pl application -am dependency:go-offline -B

COPY common common
COPY core core
COPY auth auth
COPY tntt tntt
COPY application application

RUN mvn -pl application -am package -DskipTests -B

# Runtime stage
FROM eclipse-temurin:17-jre-alpine
WORKDIR /app

RUN addgroup -S spring && adduser -S spring -G spring
USER spring:spring

COPY --from=build /app/application/target/*.jar app.jar

EXPOSE 8080

ENTRYPOINT ["java", "-jar", "app.jar"]
