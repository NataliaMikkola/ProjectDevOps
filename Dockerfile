# ---------- Stage 1: build the jar ----------
FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /app

# Copy the pom first so downloaded dependencies are cached between builds
COPY pom.xml ./
RUN mvn -B dependency:go-offline

# Copy the source code and build (tests run in GitHub Actions, so skip them here)
COPY src ./src
RUN mvn -B package -DskipTests

# ---------- Stage 2: small runtime image ----------
FROM eclipse-temurin:21-jre
WORKDIR /app

# Run as a normal user, not root
RUN useradd --system --create-home appuser
USER appuser

COPY --from=build /app/target/hotel-booking.jar app.jar

ENV SPRING_PROFILES_ACTIVE=docker
EXPOSE 8080

ENTRYPOINT ["java", "-jar", "app.jar"]
