# NekoQR

A URL shortener with QR code generation, built with Spring Boot.
Paste a long URL, get a short link such as `http://localhost:8080/aB3xK9`, and download a QR code that points to it.

## Features

- [x] Create short links with a random Base62 code or a custom alias
- [x] Redirect `GET /{code}` to the original URL and count every click
- [x] Optional expiry date; deactivate a link (it then returns `410 Gone`)
- [x] Paginated list of links, newest first
- [x] QR code PNG for each link
- [x] Input validation and JSON error responses
- [ ] Register and log in with JWT; users see and manage only their own links


## Tech Stack

| Layer | Technology |
|---|---|
| Language | Java 17 |
| Framework | Spring Boot 4 (Web MVC, Data JPA, Validation) |
| Database | MySQL 8 |
| Mapping | MapStruct, Lombok |
| QR codes | ZXing |
| API docs | springdoc-openapi (Swagger UI) |

## Screenshots

![Swagger UI](docs/screenshots/endpoint.png)

![QR code](docs/screenshots/nekoqr-mee.png)


## Getting Started

**Requirements:**  Java 17 or later, MySQL 8.0 or later (tested on MySQL 8.4 LTS).

1. **Create the database.**

2. **Check the connection settings** in `src/main/resources/application.properties`.
   The database name in `spring.datasource.url` must be `nekoqr`, and the username and password must match your MySQL.

   ```properties
   spring.datasource.url=jdbc:mysql://localhost:3306/nekoqr
   spring.datasource.username=root
   spring.datasource.password=your-password
   ```

3. **Run the app.**

   ```bash
   ./mvnw spring-boot:run        # macOS / Linux
   mvnw.cmd spring-boot:run      # Windows
   ```

4. **Open Swagger UI** at http://localhost:8080/swagger-ui.html to try every endpoint.

### Configuration

| Property | Default | Description |
|---|---|---|
| `neko.base-url` | `http://localhost:8080` | Base of every short URL and QR code. Set the `BASE_URL` environment variable to override it. |
| `neko.shortcode.length` | `6` | Length of a generated code (4 to 16). |
| `neko.shortcode.max-attempts` | `5` | How many times to regenerate a code that is already taken (1 to 20). |

## API

| Method | Path | Description | Success |
|---|---|---|---|
| POST | `/api/v1/links` | Create a short link | `201 Created` with a `Location` header |
| GET | `/api/v1/links?page=0&size=20` | List links, newest first (max 100 per page) | `200 OK` |
| GET | `/api/v1/links/{code}` | Link details and click count | `200 OK` |
| DELETE | `/api/v1/links/{code}` | Deactivate a link | `204 No Content` |
| GET | `/api/v1/links/{code}/qr?size=300` | QR code PNG (100 to 1000 px) | `200 OK` |
| GET | `/{code}` | Redirect to the original URL | `302 Found` |

Create a link:

```bash
curl -X POST http://localhost:8080/api/v1/links \
  -H "Content-Type: application/json" \
  -d '{"originalUrl": "https://spring.io", "customAlias": "spring"}'
```

Request body:

| Field | Required | Rules |
|---|---|---|
| `originalUrl` | Yes | Must start with `http://` or `https://`, at most 2048 characters |
| `customAlias` | No | 3 to 16 characters of `A-Z a-z 0-9 _ -` |
| `expiresAt` | No | A future date and time, e.g. `2027-12-31T23:59:59` |

### Errors

Every error returns the same JSON shape:

```json
{
  "status": 404,
  "error": "Not Found",
  "message": "Short link not found: spring",
  "timestamp": "2026-12-10T13:37:00Z"
}
```

| Status | When |
|---|---|
| `400 Bad Request` | The request body fails validation |
| `404 Not Found` | No link has this code |
| `409 Conflict` | The custom alias is already taken |
| `410 Gone` | The link was deactivated or has expired |
| `503 Service Unavailable` | No unused random code was found after all attempts |

