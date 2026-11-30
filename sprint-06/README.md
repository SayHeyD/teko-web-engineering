# Sprint 06

The application consists of two docker containers:

| Service    | Description                                   | URL                                    |
|------------|-----------------------------------------------|----------------------------------------|
| `frontend` | nginx serving the VIBE SPA                    | http://localhost:8866/vibe             |
| `app`      | GlassFish 8 (JDK 25) running the JAX-RS RESTful service | http://localhost:8080/vibe-1.0.0/rest  |

The `frontend` additionally proxies `/vibe-1.0.0/rest` to the `app` container, so the SPA can
reach the REST service on its own origin (`http://localhost:8866/vibe-1.0.0/rest`) without CORS.

## REST API

Base URL: `http://localhost:8080/vibe-1.0.0/rest`

| Resource        | Method | Description                                   |
|-----------------|--------|-----------------------------------------------|
| `/`             | GET    | Service status (`{"service": "VIBE REST API", "status": "ok"}`) |
| `/categories`   | GET    | BMI categories (`{"categories": [...]}`)      |
| `/statistics`   | GET    | BMI statistics per country (`{"statistics": [...]}`) |
| `/measurements` | GET    | Stored measurements (test data, JSON array)   |

All other HTTP methods are answered with `405 Method Not Allowed`, unknown resources with `404 Not Found`.

## Build and start via docker

```shell
docker compose up --build -d
```

## Build the backend without docker

```shell
cd app
mvn clean package
```

The resulting `app/target/vibe-1.0.0.war` can be deployed to a local GlassFish server.
