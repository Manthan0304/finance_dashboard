# -------- Stage 1: Build --------
FROM maven:3.9-eclipse-temurin-17 AS builder

WORKDIR /build

# Copy pom first (for caching dependencies)
COPY pom.xml .
RUN mvn dependency:go-offline

# Copy source code
COPY src ./src

# Build application
RUN mvn clean package -DskipTests

# -------- Stage 2: Runtime --------
FROM eclipse-temurin:17-jre-jammy

WORKDIR /app

# Copy built JAR
COPY --from=builder /build/target/*.jar app.jar

# Expose port (Render will override via PORT env)
EXPOSE 8080

# Run application (Render compatible)
ENTRYPOINT ["sh", "-c", "java -jar app.jar --server.port=${PORT:-8080}"]
