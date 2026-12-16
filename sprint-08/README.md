# Sprint 08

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

| Script          | Content                                                                              |
|-----------------|--------------------------------------------------------------------------------------|
| `01-schema.sql` | Creates the tables `statistic`, `category`, `category_range`, `user` and `measurement` |
| `02-data.sql`   | Fills them with the statistics, categories, test users and test measurements         |

### Tables (3rd normal form)

| Table            | Columns                                                                   |
|------------------|---------------------------------------------------------------------------|
| `statistic`      | `id`, `name`, `iso3166` (unique), `world_rank`, `total`, `male`, `female` |
| `category`       | `id`, `name` (unique), `sort_order`                                       |
| `category_range` | `id`, `category_id` → `category`, `subcategory`, `minimal`, `maximal`, `sort_order` |
| `user`           | `id`, `firstname`, `lastname`, `login` (unique), `password`, `salt`       |
| `measurement`    | `id`, `date`, `user_id` → `user`, `height`, `weight`                      |

Compared to sprint 07, two redundancies were removed to reach the 3rd normal form:

- The general category name (e.g. "Underweight") was repeated for every specific range. It is now stored once in
  `category` and referenced by `category_range.category_id`.
- `measurement.login` repeated the login of the user; a measurement now references its user by `user_id`.

### Passwords (REQ 0053, REQ 0054)

Passwords are never stored in plain text. On registration and on every password change, the service generates a
new cryptographically random salt of 16 bytes (`SecureRandom`) and stores it together with the
PBKDF2-HMAC-SHA256 hash (600'000 iterations, 32 bytes) of password and salt
(`ch.teko.vibe.security.PasswordHasher`).

```shell
docker compose exec db mysql -uroot -proot vibe -e "SELECT login, HEX(password), HEX(salt) FROM user"
```

### Test users

All test users have the password `vibe2026`:

| Login   | Name           |
|---------|----------------|
| `felix` | Felix Muster   |
| `beate` | Beate Beispiel |
| `chris` | Chris Meier    |
| `dana`  | Dana Keller    |

Stored measurements survive restarts. To reset the database to its initial state, remove the volume:

```shell
docker compose down -v
```

The backend accesses the database via JPA (EclipseLink, provided by GlassFish):

- `app/src/main/webapp/WEB-INF/web.xml` defines the data source `java:app/jdbc/vibe`
  (MySQL Connector/J is bundled in the WAR).
- `app/src/main/resources/META-INF/persistence.xml` defines the persistence unit `vibe`.
- The entities live in `ch.teko.vibe.entity`, the repositories in `ch.teko.vibe.repository`.
- Password hashing, tokens and the authentication filter live in `ch.teko.vibe.security`.

The data source connects to the host `db` (the compose service). When deploying the WAR to a GlassFish
running directly on the host, change the host in `web.xml` to `localhost`.

## REST API

Base URL: `http://localhost:8080/vibe-1.0.0/rest`

| Resource             | Method | Login | Description                                                       |
|----------------------|--------|-------|-------------------------------------------------------------------|
| `/`                  | GET    |       | Service status (`{"service": "VIBE REST API", "status": "ok"}`)   |
| `/users`             | POST   |       | Registers a new user                                              |
| `/users/login`       | POST   |       | Checks login and password, returns a token                        |
| `/users/logout`      | POST   | ✓     | Ends the session of the token                                     |
| `/users/me`          | GET    | ✓     | The logged-in user                                                |
| `/users/me/password` | PUT    | ✓     | Changes the password of the logged-in user                        |
| `/categories`        | GET    | ✓     | BMI categories (`{"categories": [...]}`)                          |
| `/statistics`        | GET    | ✓     | BMI statistics per country (`{"statistics": [...]}`)              |
| `/measurements`      | GET    | ✓     | Measurements of the logged-in user (JSON array)                   |
| `/measurements`      | POST   | ✓     | Stores a new measurement for the logged-in user                   |

All other HTTP methods are answered with `405 Method Not Allowed`, unknown resources with `404 Not Found`.
Errors have the body `{"error": "..."}`.

### Authentication (REQ 0052)

All persisted data is only accessible after a login. `POST /users/login` returns a random token, which has to be
sent with every request to a resource marked with ✓:

```
Authorization: Bearer <token>
```

Requests without a valid token are answered with `401 Unauthorized`. Tokens are kept in memory of the service and
are valid for 8 hours; restarting the service logs out all users. A password change logs out all other sessions of
the user.

### Examples

```shell
BASE=http://localhost:8080/vibe-1.0.0/rest

# Register (201 Created, 400 Bad Request for invalid data, 409 Conflict if the login is taken)
curl -i -X POST $BASE/users -H 'Content-Type: application/json' \
  -d '{"firstname": "Anna", "lastname": "Test", "login": "anna", "password": "secret123"}'

# Login (200 OK with {"token": "...", "user": {...}}, 401 Unauthorized for wrong login data)
TOKEN=$(curl -s -X POST $BASE/users/login -H 'Content-Type: application/json' \
  -d '{"login": "anna", "password": "secret123"}' | sed -E 's/.*"token":"([^"]+)".*/\1/')

# Read the logged-in user
curl -i $BASE/users/me -H "Authorization: Bearer $TOKEN"

# Change the password (204 No Content, 403 Forbidden if the current password is wrong)
curl -i -X PUT $BASE/users/me/password -H "Authorization: Bearer $TOKEN" -H 'Content-Type: application/json' \
  -d '{"currentPassword": "secret123", "newPassword": "secret456"}'

# Store a measurement (201 Created)
curl -i -X POST $BASE/measurements -H "Authorization: Bearer $TOKEN" -H 'Content-Type: application/json' \
  -d '{"date": "16.12.2026", "height": 180.0, "weight": 80.0}'
```

| Field      | Rules                                              |
|------------|----------------------------------------------------|
| `login`    | 3 to 50 letters, digits, `.`, `_` or `-`; case-insensitive (stored in lower case) |
| `password` | 8 to 128 characters                                |
| `firstname`, `lastname` | required, max. 100 characters         |
| `date`     | date of the measurement (`dd.MM.yyyy`)             |
| `height`   | body height in cm                                  |
| `weight`   | body mass in kg                                    |

## Web application

- **Register** creates a new account and logs in right away.
- **Login** checks the login data; the token is kept in the `sessionStorage` of the browser tab.
- **My Account** shows the user and allows to change the password.
- **Logout** ends the session.
- **BMI Statistics** and **BMI Categories** require a login; without one, the user is sent to the login page and
  brought back after logging in.
- **Calculate BMI** works without a login; the **Save measurement** button is only shown when logged in and stores
  the current date, height and weight for the logged-in user.

## Build and start via docker

```shell
docker compose up --build -d
```

Note: the ports 8866, 8080 and 3306 must be free (e.g. stop the sprint 07 stack first).

## Build the backend without docker

```shell
cd app
mvn clean package
```

The resulting `app/target/vibe-1.0.0.war` can be deployed to a local GlassFish server.
