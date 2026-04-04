# -------- Stage 1: Build --------
FROM maven:3.9-eclipse-temurin-17 AS builder

WORKDIR /build

# Copy from nested path (IMPORTANT FIX)
COPY finance_dashboard/pom.xml .
COPY finance_dashboard/src ./src

# Build
RUN mvn clean package -DskipTests

# -------- Stage 2: Runtime --------
FROM eclipse-temurin:17-jre-jammy

WORKDIR /app

COPY --from=builder /build/target/*.jar app.jar

EXPOSE 8080

ENTRYPOINT ["sh", "-c", "java -jar app.jar --server.port=${PORT:-8080}"]
