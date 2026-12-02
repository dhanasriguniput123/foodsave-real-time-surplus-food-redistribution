# FoodSave

**Good food, shared well.** An expiry-aware surplus food redistribution app with a Java Spring Boot backend and responsive browser interface.

## Run locally
Requirements: Java 17+ and Maven 3.9+. Run `mvn spring-boot:run`, then open http://localhost:8080.

## Features
- Browse fresh neighborhood food with search and category filters.
- Expired listings are hidden and cannot be claimed.
- Claim donations and list new food with pickup location and expiry.
- Dockerfile and GitHub Actions build workflow included.

## API
- GET /api/donations — list fresh donations; supports category and q filters.
- POST /api/donations — create a donation.
- POST /api/donations/{id}/claim — claim a listing.
- GET /api/stats — summary counters.

GitHub Actions builds the app on pushes to main. For a live website, deploy the Docker image on a Java container host at port 8080. The demo uses in-memory data that resets on restart.
