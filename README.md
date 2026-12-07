# URL Shortener

<!-- ## Project Overview -->

The **URL Shortener Service** is a web-based utility application designed to transform long, unwieldy Uniform Resource Locators (URLs) into compact, easy-to-share aliases (short links). When an end user accesses a generated short link, the service resolves the unique identifier and seamlessly redirects the user's browser to the original destination URL.

The system follows a clean, layered backend architecture backed by a relational database for persistent storage and a lightweight web interface for immediate user interaction.

## Screenshot

![App Screenshot](docs/screenshots/image1.png)

## Problem Statement

Long URLs—frequently containing deep directory paths, session identifiers, and lengthy query parameters—create significant friction across modern digital communication channels:

1. **Usability & Aesthetics:** Long links appear cluttered, are difficult to read, and frequently break or wrap awkwardly in emails, messaging apps, and printed materials.
2. **Character Constraints:** Social media platforms, SMS messages, and microblogging tools enforce strict character limits where lengthy URLs consume valuable message space.
3. **Manual Entry Errors:** Users attempting to transcribe or share long links manually are prone to typographical errors, resulting in broken navigation.
4. **Redundant Storage:** Without centralized deduplication, repeatedly shortening the same destination URL wastes storage and creates unnecessary duplicate aliases.

This project addresses these challenges by providing a reliable, fast, and deterministic link-shortening and redirection mechanism.

## Features

### Core Features
* **URL Shortening:** Converts any valid long URL into a concise, fixed-length (6-character) alphanumeric alias.
* **Idempotent Link Generation (Deduplication):** Automatically detects if a submitted long URL has already been shortened and returns the existing short link instead of generating a redundant entry.
* **Instant HTTP Redirection:** Resolves incoming short codes and redirects visitors directly to the corresponding original URL.
* **Expiration Metadata Support:** Supports recording creation timestamps and optional expiration timestamps for lifecycle management.
* **Web User Interface:** Provides a clean, browser-accessible form allowing users to submit long URLs and immediately copy or test their generated short links.
* **Graceful Error Handling:** Communicates clear feedback for invalid inputs and returns standard HTTP `404 Not Found` responses for unknown or nonexistent short codes.


## Technology stack

- Java 21
- Spring Boot, Spring Web, Spring Data JPA, and Jakarta Validation
- Gradle
- MySQL and MySQL Connector/J
- Lombok
- HTML, CSS, and vanilla JavaScript

## Architecture

The application uses a layered monolithic design:

```text
Browser / HTTP client
  -> Static UI and controller layer
  -> Transactional service layer
  -> Spring Data JPA repository layer
  -> MySQL (`short_urls`)
```

- The controller handles HTTP routes, validation, response DTOs, redirects, and status codes.
- The service handles deduplication, short-code collision checks, persistence, and resolution.
- The repository provides `findByShortCode` and `findByOriginalUrl` lookups.
- The `ShortCodeGenerator` utility generates cryptographically secure Base62 codes.

## API

The local development base URL is `http://localhost:8081`.

| Method | Route | Description | Success |
| --- | --- | --- | --- |
| `GET` | `/` | Serves the browser UI. | `200 OK` |
| `POST` | `/shorten` | Creates or retrieves a short URL. | `200 OK` |
| `GET` | `/{shortCode}` | Redirects to the original URL. | `302 Found` |

### Create or retrieve a short URL

`POST /shorten`

```json
{
  "originalUrl": "https://github.com/spring-projects/spring-boot"
}
```

Successful responses include the short code, complete short URL, original URL, creation timestamp, and optional expiration timestamp.

```json
{
  "shortCode": "aB9x2Q",
  "shortUrl": "http://localhost:8081/aB9x2Q",
  "originalUrl": "https://github.com/spring-projects/spring-boot",
  "createdAt": "2026-12-05T13:28:00Z",
  "expiresAt": null
}
```

Invalid or malformed URL requests return `400 Bad Request`. Unknown short codes return `404 Not Found`.

## Data model

The service persists URL mappings in the `short_urls` table.

| Column | Type | Description |
| --- | --- | --- |
| `id` | `BIGINT` | Auto-increment primary key. |
| `short_code` | `VARCHAR(10)` | Case-sensitive, unique short code. |
| `original_url` | `TEXT` | Original destination URL. |
| `created_at` | `DATETIME(6)` | UTC creation timestamp. |
| `expires_at` | `DATETIME(6)` | Optional UTC expiration timestamp. |

## Configuration and running locally

The application listens on port `8081`. Database settings are loaded from environment variables or an optional `.env` file:

```properties
DB_URL=jdbc:mysql://<host>:<port>/<database>
DB_USERNAME=<username>
DB_PASSWORD=<password>
```

Run the application with the Gradle wrapper:

```powershell
.\gradlew.bat bootRun
```

## Tests

The project contains tests for the short-code generator, service behavior, controller routes/error responses, and Spring application context.

Run tests with:

```powershell
.\gradlew.bat test
```

## Current status

The core shortening, deduplication, redirect, browser UI, and error-handling flow is implemented. Remaining planned work includes broader unit and integration coverage and replacing Hibernate auto-DDL with versioned database migrations before production use.
