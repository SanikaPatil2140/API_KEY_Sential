# ===================================================================
# Multi-stage Dockerfile for API Key Sentinel
# ===================================================================

# Stage 1: Build the Application
FROM maven:3.9.9-eclipse-temurin-21-alpine AS builder
WORKDIR /app

# Cache Maven dependencies
COPY pom.xml .
RUN mvn dependency:go-offline -B

# Copy source code and build executable jar
COPY src ./src
RUN mvn clean package -DskipTests

# Stage 2: Minimal Lightweight Runtime Image
FROM eclipse-temurin:21-jre-alpine
WORKDIR /app

# Security: Create non-root system user
RUN addgroup -S sentinelgroup && adduser -S sentineluser -G sentinelgroup

# Copy compiled jar from builder stage
COPY --from=builder /app/target/api-key-sentinel-1.0.0.jar app.jar

# Set ownership
RUN chown -R sentineluser:sentinelgroup /app
USER sentineluser

# Expose HTTP port
EXPOSE 8080

# Configure JVM options for containerized environments
ENV JAVA_OPTS="-XX:+UseContainerSupport -XX:MaxRAMPercentage=75.0"

ENTRYPOINT ["sh", "-c", "java $JAVA_OPTS -jar app.jar"]

