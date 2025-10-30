# syntax=docker/dockerfile:1

# Build stage
FROM maven:3.9.9-eclipse-temurin-17 AS builder
WORKDIR /app
COPY pom.xml .
RUN --mount=type=cache,target=/root/.m2 mvn -q -e -DskipTests dependency:go-offline
COPY src ./src
RUN --mount=type=cache,target=/root/.m2 mvn -q -DskipTests package

# Runtime stage
FROM eclipse-temurin:17-jre-alpine
WORKDIR /app

# Set a non-root user for better security (UID 1001)
RUN addgroup -S app && adduser -S app -G app

# Copy fat jar from builder
COPY --from=builder /app/target/*.jar /app/app.jar

EXPOSE 8080
USER app
ENTRYPOINT ["java","-jar","/app/app.jar"]
