# Sprint 07

The application consists of three docker containers:

| Service    | Description                                             | URL                                   |
|------------|---------------------------------------------------------|---------------------------------------|
| `frontend` | nginx serving the VIBE SPA                              | http://localhost:8866/vibe            |
| `app`      | GlassFish 8 (JDK 25) running the JAX-RS RESTful service | http://localhost:8080/vibe-1.0.0/rest |
| `db`       | MySQL 9.5.0 with the database `vibe` (`root` / `root`)  | `localhost:3306`                      |

The `frontend` additionally proxies `/vibe-1.0.0/rest` to the `app` container, so the SPA can
reach the REST service on its own origin (`http://localhost:8866/vibe-1.0.0/rest`) without CORS.

## Database

On its first start (empty volume `db-data`) the MySQL container runs the scripts in `db/init/`:

| Script           | Content                                                        |
|------------------|----------------------------------------------------------------|
| `01-schema.sql`  | Creates the tables `statistic`, `category` and `measurement`   |
| `02-data.sql`    | Fills them with the statistics, categories and test measurements |

Stored measurements survive restarts. To reset the database to its initial state, remove the volume:

```shell
docker compose down -v
```

The backend accesses the database via JPA (EclipseLink, provided by GlassFish):

- `app/src/main/webapp/WEB-INF/web.xml` defines the data source `java:app/jdbc/vibe`
  (MySQL Connector/J is bundled in the WAR).
- `app/src/main/resources/META-INF/persistence.xml` defines the persistence unit `vibe`.
- The entities live in `ch.teko.vibe.entity`, the repositories in `ch.teko.vibe.repository`.

The data source connects to the host `db` (the compose service). When deploying the WAR to a GlassFish
running directly on the host, change the host in `web.xml` to `localhost`.

## REST API

Base URL: `http://localhost:8080/vibe-1.0.0/rest`

| Resource        | Method | Description                                                       |
|-----------------|--------|-------------------------------------------------------------------|
| `/`             | GET    | Service status (`{"service": "VIBE REST API", "status": "ok"}`)   |
| `/categories`   | GET    | BMI categories from table `category` (`{"categories": [...]}`)    |
| `/statistics`   | GET    | BMI statistics per country from table `statistic` (`{"statistics": [...]}`) |
| `/measurements` | GET    | Stored measurements from table `measurement` (JSON array)         |
| `/measurements` | POST   | Stores a new measurement in table `measurement`                   |

All other HTTP methods are answered with `405 Method Not Allowed`, unknown resources with `404 Not Found`.

### Store a measurement

```shell
curl -i -X POST http://localhost:8080/vibe-1.0.0/rest/measurements \
  -H 'Content-Type: application/json' \
  -d '{"date": "11.12.2026", "user": "felix", "height": 180.0, "weight": 80.0}'
```

| Field    | Description                     |
|----------|---------------------------------|
| `date`   | Date of the measurement (`dd.MM.yyyy`) |
| `user`   | Login of the user (max. 50 characters) |
| `height` | Body height in cm               |
| `weight` | Body mass in kg                 |

Responses: `201 Created` with the stored measurement, or `400 Bad Request` with `{"error": "..."}` for
missing/invalid data.

In the web application, the page **Calculate BMI** has a *Login* field and a **Save measurement** button.
After a successful calculation, the button sends the current date, the login and the calculated height and
weight to the service.

## Build and start via docker

```shell
docker compose up --build -d
```

Note: the ports 8866, 8080 and 3306 must be free (e.g. stop the sprint 06 stack first).

## Build the backend without docker

```shell
cd app
mvn clean package
```

The resulting `app/target/vibe-1.0.0.war` can be deployed to a local GlassFish server.
