# ---------- Stage 1: build the jar ----------
FROM eclipse-temurin:21-jdk AS build
WORKDIR /app
COPY .mvn .mvn
COPY mvnw pom.xml ./
COPY src src
# Tests are skipped here: they need Docker themselves (Testcontainers) and already run in CI.
RUN ./mvnw -B clean package -DskipTests

# ---------- Stage 2: a small image that only runs it ----------
FROM eclipse-temurin:21-jre
WORKDIR /app
# Run as a normal user, not as root.
RUN useradd --system --create-home appuser
COPY --from=build /app/target/*.jar app.jar
USER appuser
EXPOSE 8080
# Free hosting has about 512 MB of memory, so keep the Java process small.
ENV JAVA_TOOL_OPTIONS="-XX:MaxRAMPercentage=70 -XX:+UseSerialGC -XX:TieredStopAtLevel=1"
ENTRYPOINT ["java", "-jar", "app.jar"]