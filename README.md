# HomeSearch

A full-stack property search platform built with Java Spring Boot and React. The backend ingests 50,000+ listings from a seed CSV (or nightly from an external URL), stores them in PostgreSQL via Hibernate ORM, and serves sub-150ms filtered search results through a REST API. The React frontend pairs a multi-field filter panel and city autocomplete with an interactive Leaflet.js map showing results as clickable markers.

## Screenshots

**Split view — listings alongside interactive map**
![Split view](docs/split-view.jpg)

**List view — color-coded cards by property type**
![List view](docs/list-view.jpg)

**City autocomplete — type to filter, select to auto-fill state**
![City autocomplete](docs/autocomplete.jpg)

**Listing detail page**
![Detail page](docs/detail-page.jpg)

**Price history chart (Recharts)**
![Price history](docs/price-history.jpg)

## Tech Stack

| Layer          | Technology                                           |
|----------------|------------------------------------------------------|
| Backend        | Java 17, Spring Boot 3.2, Hibernate (JPA), Maven     |
| Database       | PostgreSQL 15, HikariCP connection pool              |
| Frontend       | React 18, Vite, React Router 6, Leaflet.js, Recharts |
| HTTP Client    | Axios                                                |
| Containerization | Docker, Docker Compose, nginx                      |
| Testing        | JUnit 5, Spring MockMvc, Mockito                     |
| Load Testing   | JMeter (500 concurrent users, 10K+ requests)         |
| API Docs       | Springdoc OpenAPI (Swagger UI)                       |

## Quickstart

### Option 1 — Docker Compose (recommended)

```bash
# 1. Clone and enter the repo
git clone https://github.com/pratheekeranki/home-listings-search.git
cd home-listings-search

# 2. Launch all three services (postgres, backend, frontend)
docker compose up --build

# 3. Open in browser
#    Frontend:   http://localhost
#    API:        http://localhost:8080/api/search
#    Swagger UI: http://localhost:8080/swagger-ui.html
```

On first startup the backend seeds the database with 51,000 listings from `data/listings_seed.csv` (takes ~30–60 seconds). Subsequent restarts skip seeding.

### Option 2 — Local development

**Prerequisites:** Java 17+, Maven 3.9+, Node 20+, PostgreSQL 15+

```bash
# Start PostgreSQL (or use Docker for just the DB)
docker compose up postgres -d

# Backend
cd backend
mvn spring-boot:run

# Frontend (new terminal)
cd frontend
npm install
npm run dev
# → http://localhost:3000
```

## Environment Variables

| Variable                   | Default                              | Description                              |
|----------------------------|--------------------------------------|------------------------------------------|
| `SPRING_DATASOURCE_URL`    | `jdbc:postgresql://localhost:5432/homelistings` | PostgreSQL JDBC connection string |
| `SPRING_DATASOURCE_USERNAME` | `homelistings`                    | Database username                        |
| `SPRING_DATASOURCE_PASSWORD` | `homelistings`                    | Database password                        |
| `SEED_CSV_PATH`            | `data/listings_seed.csv`             | Path to the seed CSV file                |
| `INGESTION_EXTERNAL_URL`   | *(empty)*                            | External dataset URL for nightly job     |
| `CORS_ALLOWED_ORIGINS`     | `http://localhost:3000,...`          | Comma-separated allowed origins          |
| `VITE_API_BASE_URL`        | *(empty)*                            | Frontend API base URL (dev only)         |

Copy `.env` and update values before running locally.

## Folder Structure

```
home-listings-search/
├── backend/
│   ├── src/main/java/com/homelistings/
│   │   ├── controller/          # ListingsController, SearchController
│   │   ├── service/             # ListingService, SearchService, IngestionService
│   │   ├── repository/          # ListingRepository (JPA)
│   │   ├── model/               # Listing, PriceHistory, ListingStatus
│   │   ├── dto/                 # SearchRequest, ListingResponse, SearchResponse
│   │   ├── ingestion/           # DataIngestionJob.java (@Scheduled + CommandLineRunner)
│   │   └── config/              # CorsConfig, SwaggerConfig
│   ├── src/test/                # JUnit unit + MockMvc integration tests
│   ├── pom.xml
│   └── Dockerfile
├── frontend/
│   ├── src/
│   │   ├── components/          # FilterPanel, MapView, ListingCard
│   │   ├── pages/               # SearchPage, ListingDetailPage
│   │   ├── api/                 # listingsApi.js (axios)
│   │   └── App.jsx
│   ├── package.json
│   ├── vite.config.js
│   ├── nginx.conf               # Production nginx config (SPA + API proxy)
│   └── Dockerfile
├── data/
│   └── listings_seed.csv        # 51,000 property listings (generated)
├── .jmeter/
│   └── load-test.jmx            # JMeter test plan (500 users, 10K requests)
├── docker-compose.yml
├── .env                         # Environment variable template
├── .gitignore
└── README.md
```

## API Endpoints

| Method | Path                 | Description                                     |
|--------|----------------------|-------------------------------------------------|
| `POST` | `/api/search`        | Filtered, paginated listing search              |
| `GET`  | `/api/listings`      | All listings (admin/debug)                      |
| `GET`  | `/api/listings/{id}` | Single listing with price history               |
| `GET`  | `/swagger-ui.html`   | Interactive API documentation                   |
| `GET`  | `/api-docs`          | OpenAPI JSON spec                               |

### Example Search Request

```bash
curl -s -X POST http://localhost:8080/api/search \
  -H "Content-Type: application/json" \
  -d '{
    "city": "Seattle",
    "state": "WA",
    "minPrice": 400000,
    "maxPrice": 900000,
    "minBedrooms": 3,
    "sortBy": "price",
    "page": 0,
    "size": 20
  }' | jq '.listings | length'
```

### Bounding-Box (Map Viewport) Search

```bash
curl -s -X POST http://localhost:8080/api/search \
  -H "Content-Type: application/json" \
  -d '{
    "latMin": 47.55,
    "latMax": 47.70,
    "lonMin": -122.40,
    "lonMax": -122.25,
    "page": 0,
    "size": 40
  }' | jq '.totalElements'
```

## Running Tests

```bash
cd backend
mvn test
```

Tests cover:
- `SearchControllerTest` — MockMvc integration tests for all search scenarios
- `SearchServiceTest` — unit tests verifying filter delegation to the repository
- `IngestionServiceTest` — CSV parsing, batch saving, and malformed-row skipping

## Load Testing

```bash
# Requires Apache JMeter 5.6+
# Download: https://jmeter.apache.org/download_jmeter.cgi

jmeter -n \
  -t .jmeter/load-test.jmx \
  -l .jmeter/results.jtl \
  -e -o .jmeter/report/

# Open .jmeter/report/index.html to view the HTML dashboard
```

The test plan simulates 500 concurrent users each issuing 20 search requests over a 60-second ramp-up window (10,000 total requests). The HikariCP pool is tuned to `maximum-pool-size: 20` to sustain p95 < 150ms.

## Performance Tuning

If p95 climbs above 150ms, try:
1. Add database indexes (already present on city/state/price/bedrooms/lat/lon)
2. Increase `spring.datasource.hikari.maximum-pool-size` in `application.yml`
3. Add a Redis cache layer in front of `SearchService.search()`
4. Upgrade PostgreSQL instance to a memory-optimized instance type
