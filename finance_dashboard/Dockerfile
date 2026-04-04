# -------- Stage 1: Build --------
FROM maven:3.9-eclipse-temurin-17 AS builder

WORKDIR /build

# Copy only necessary files first (better caching)
COPY pom.xml .
RUN mvn dependency:go-offline

# Copy source code
COPY src ./src

# Build jar
RUN mvn clean package -DskipTests

# -------- Stage 2: Runtime --------
FROM eclipse-temurin:17-jre-jammy

WORKDIR /app

# Copy built jar
COPY --from=builder /build/target/*.jar app.jar

# Render uses dynamic PORT → IMPORTANT
ENV PORT=8080

EXPOSE 8080

# Run app with dynamic port support
ENTRYPOINT ["sh", "-c", "java -jar app.jar --server.port=${PORT}"]