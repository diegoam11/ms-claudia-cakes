# ============================================================================
# Stage 1: Build (Maven + JDK 17)
# ============================================================================
FROM eclipse-temurin:17-jdk-jammy AS builder

WORKDIR /build

# Copy Maven wrapper and pom first to leverage Docker layer caching
COPY .mvn .mvn
COPY mvnw pom.xml ./
RUN chmod +x mvnw && ./mvnw dependency:go-offline -B

# Copy source code and OpenAPI spec, then build the executable JAR
COPY src src
RUN ./mvnw package -DskipTests -B \
    && mv target/ms-claudia-cakes-*.jar target/app.jar

# ============================================================================
# Stage 2: Runtime (JRE 17 slim, non-root user)
# ============================================================================
FROM eclipse-temurin:17-jre-jammy AS runtime

RUN apt-get update \
    && apt-get install -y --no-install-recommends curl \
    && rm -rf /var/lib/apt/lists/* \
    && groupadd --system appgroup \
    && useradd --system --gid appgroup --no-create-home appuser

WORKDIR /app

COPY --from=builder --chown=appuser:appgroup /build/target/app.jar /app/app.jar

USER appuser

EXPOSE 8080

# JVM memory limits tuned for a 2 GB RAM server (override via JAVA_OPTS)
ENV JAVA_OPTS="-Xms128m -Xmx384m -XX:+UseSerialGC"

HEALTHCHECK --interval=30s --timeout=5s --start-period=30s --retries=3 \
    CMD curl -fsS http://localhost:8080/actuator/health || exit 1

ENTRYPOINT ["sh", "-c", "exec java $JAVA_OPTS -jar /app/app.jar"]
