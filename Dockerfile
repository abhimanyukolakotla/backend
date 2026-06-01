# ── Stage 1: Build ────────────────────────────────────────────────────────────
# eclipse-temurin:17-jdk-jammy supports linux/amd64 and linux/arm64
FROM eclipse-temurin:17-jdk-jammy AS builder
WORKDIR /app

# Copy Gradle wrapper and dependency descriptors first for layer caching
COPY gradlew settings.gradle build.gradle ./
COPY gradle ./gradle
RUN chmod +x gradlew && ./gradlew dependencies --no-daemon --quiet || true

# Copy source and build the fat jar
COPY src ./src
RUN ./gradlew bootJar --no-daemon -x test

# ── Stage 2: Runtime ──────────────────────────────────────────────────────────
# Use jammy (Ubuntu 22.04) JRE — has arm64 support unlike the alpine variant
FROM eclipse-temurin:17-jre-jammy
WORKDIR /app

# Create a non-root user
RUN groupadd -r spotify && useradd -r -g spotify spotify

# Persistent volume mount point for the H2 file DB
RUN mkdir -p /app/data && chown spotify:spotify /app/data

COPY --from=builder /app/build/libs/*.jar app.jar
RUN chown spotify:spotify app.jar

USER spotify

EXPOSE 8080

ENTRYPOINT ["java", "-Duser.timezone=Asia/Kolkata", "-Dspring.jpa.hibernate.ddl-auto=update", "-jar", "app.jar"]
