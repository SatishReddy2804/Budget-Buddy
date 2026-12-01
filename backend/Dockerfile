# ==========================================
# Stage 1: Build JAR with Maven & JDK 17
# ==========================================
FROM maven:3.9.9-eclipse-temurin-17 AS builder

WORKDIR /app

# Cache dependencies
COPY pom.xml .
RUN mvn dependency:go-offline -B

# Copy source code, run tests, and build production package
COPY src ./src
RUN mvn clean package -B

# ==========================================
# Stage 2: Minimal Production JRE Runtime
# ==========================================
FROM eclipse-temurin:17-jre-jammy

# Install Tesseract OCR native binaries and language pack for receipt scanning
RUN apt-get update && apt-get install -y --no-install-recommends \
    tesseract-ocr \
    tesseract-ocr-eng \
    libtesseract-dev \
    curl \
    && rm -rf /var/lib/apt/lists/*

WORKDIR /app

# Create non-root application user and persistent uploads directory
RUN groupadd -r budgetbuddy && useradd -r -g budgetbuddy -u 10001 budgetbuddy \
    && mkdir -p /app/uploads /var/data/uploads \
    && chown -R budgetbuddy:budgetbuddy /app /var/data/uploads

# Copy compiled JAR from builder stage
COPY --from=builder --chown=budgetbuddy:budgetbuddy /app/target/budget-buddy-backend-*.jar app.jar

USER budgetbuddy

# Default Render port is 10000
ENV PORT=10000
ENV SPRING_PROFILES_ACTIVE=prod
ENV UPLOAD_DIR=/var/data/uploads

EXPOSE 10000

# Container healthcheck using Spring Actuator
HEALTHCHECK --interval=30s --timeout=5s --start-period=60s --retries=3 \
  CMD sh -c "curl -f http://localhost:${PORT:-10000}/actuator/health || exit 1"

# Spring Boot reads PORT directly via server.port=${PORT:10000} in application-prod.yml
ENTRYPOINT ["java", "-Djava.security.egd=file:/dev/./urandom", "-jar", "app.jar"]
