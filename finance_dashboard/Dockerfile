# -------- Stage 1: Build --------
FROM maven:3.9-eclipse-temurin-17 AS builder

WORKDIR /build

# Copy files (IMPORTANT FIX)
COPY . .

# Build project
RUN mvn clean package -DskipTests

# -------- Stage 2: Runtime --------
FROM eclipse-temurin:17-jre-jammy

WORKDIR /app

# Copy jar
COPY --from=builder /build/target/*.jar app.jar

EXPOSE 8080

ENTRYPOINT ["sh", "-c", "java -jar app.jar --server.port=${PORT:-8080}"]
