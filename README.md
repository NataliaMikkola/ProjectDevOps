# Hotel Kuusi – hotel booking app

A small Spring Boot + Thymeleaf app for booking hotel rooms, built for a DevOps course.

Features:
- List rooms and filter them by maximum price per night
- Book a room for a date range (with checks for past dates, invalid ranges and double bookings)
- See and cancel bookings

Bookings are stored in memory, so they reset when the app restarts.

## Run locally

In IntelliJ: open this folder, then run `HotelBookingApplication`. From a terminal (needs Maven installed):

```bash
mvn spring-boot:run
```

Open http://localhost:8080

## Run the tests

```bash
mvn test
```

## Run with Docker

```bash
docker build -t hotel-booking .
docker run -p 8080:8080 hotel-booking
```

Or with Docker Compose:

```bash
docker compose up --build
```

## CI/CD with GitHub Actions

`.github/workflows/ci.yml` runs on every push and pull request to `main`:

1. **Build and test**: compiles the app and runs all unit tests with Maven.
2. **Build Docker image**: if the tests pass, builds the Docker image. On pushes to `main` the image is also published to GitHub Container Registry (`ghcr.io/<owner>/<repo>`).

Run the published image:

```bash
docker run -p 8080:8080 ghcr.io/<owner>/<repo>:latest
```
