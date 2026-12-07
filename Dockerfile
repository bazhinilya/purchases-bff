FROM eclipse-temurin:25-jre-alpine AS builder

WORKDIR /app

COPY gradlew gradle build.gradle settings.gradle ./
RUN chmod +x gradlew

COPY src src
RUN ./gradlew build -x test --no-daemon

# --- Runtime stage ---
FROM eclipse-temurin:25-jre-alpine

WORKDIR /app

RUN addgroup -S appgroup && adduser -S appuser -G appgroup

COPY --from=builder /app/build/libs/app.jar app.jar

RUN chown -R appuser:appgroup /app
USER appuser

EXPOSE 8080

HEALTHCHECK --interval=30s --timeout=3s --start-period=40s --retries=3 \
  CMD wget -qO- http://localhost:8080/actuator/health | grep -q '"status":"UP"'

ENTRYPOINT ["java", \
  "-XX:+UseContainerMemory", \
  "-XX:MaxRAMPercentage=75.0", \
  "-Djava.security.egd=file:/dev/./urandom", \
  "-jar", "app.jar"]
