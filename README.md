# Library API
It's was a scratch for main project : colibrai.org - Please support us! 
A REST backend for a digital library and reading application. It manages books,
authors, comments and ratings, user accounts, and reader interactions such as
following authors, liking books, and tracking reading progress. Book files and
cover images are stored on Google Drive.

## Tech stack

- Java 17, Spring Boot 3.2
- Spring Web, Spring Data JPA (Hibernate)
- PostgreSQL
- Google Drive API v3 (file storage)
- BCrypt password hashing
- Lombok
- JUnit 5, Mockito, AssertJ

## Features

- **Books** — CRUD, status lifecycle (`DRAFT`, `ACTIVE`, `INACTIVE`, `ARCHIVED`),
  genres, cover images, and uploadable content files (PDF/EPUB).
- **Authors** — CRUD with nickname and avatar.
- **Comments & ratings** — threaded comments with replies, per-book average rating.
- **Accounts** — registration and login with hashed passwords and session tokens.
- **Interactions** — follow/unfollow authors, like/unlike books, track reading
  progress and reading statistics.
- **Drafts** — create an empty draft book, then upload a file to promote it to
  `ACTIVE`.

## Project structure

```
src/main/java/com/example/LibraryApi
├── config/        Google Drive OAuth configuration
├── entity/        JPA entities and enums
├── repository/    Spring Data repositories
├── service/       Service interfaces and implementations
└── web/
    ├── controllers/  REST controllers
    └── dto/          Request/response DTOs
src/test/java/...   Unit tests (Mockito)
```

## Prerequisites

- JDK 17–21
- Maven 3.9+
- PostgreSQL 13+
- A Google Cloud OAuth client (`credentials.json`) if you use the Drive features

## Configuration

Database connection and credentials are read from environment variables, with
local-development defaults:

| Variable      | Default                                          |
|---------------|--------------------------------------------------|
| `DB_URL`      | `jdbc:postgresql://localhost:5432/postgres`      |
| `DB_USERNAME` | `postgres`                                        |
| `DB_PASSWORD` | `postgres`                                        |

```bash
export DB_URL=jdbc:postgresql://localhost:5432/library
export DB_USERNAME=library
export DB_PASSWORD=your-password
```

### Google Drive credentials

`credentials.json` is **not** committed (it contains secrets). To use the file
upload features, place your own OAuth client file at
`src/main/resources/credentials.json`. On first run the app opens a browser to
complete the OAuth consent flow and caches the token under `tokens/`.

## Build and run

```bash
# Run the test suite
mvn clean test

# Start the application (requires a running PostgreSQL)
mvn spring-boot:run
```

The server starts on `http://localhost:8080`.

## Tests

The project ships with unit tests for the service layer (books, authors,
comments, accounts, drafts, and interactions), built with JUnit 5, Mockito, and
AssertJ. They run without any external services:

```bash
mvn test
```

## API reference

All endpoints are prefixed with `/api`.

### Auth — `/api/auth`
| Method | Path        | Description                  |
|--------|-------------|------------------------------|
| POST   | `/register` | Create an account            |
| POST   | `/login`    | Log in, returns a token      |
| GET    | `/me`       | Current user from token      |

### Authors — `/api/authors`
| Method | Path     | Description        |
|--------|----------|--------------------|
| GET    | `/`      | List authors       |
| GET    | `/{id}`  | Get an author      |
| POST   | `/`      | Create an author   |
| PUT    | `/{id}`  | Update an author   |
| DELETE | `/{id}`  | Delete an author   |

### Books — `/api/books`
| Method | Path           | Description                          |
|--------|----------------|--------------------------------------|
| GET    | `/`            | List books                           |
| GET    | `/{id}`        | Get a book                           |
| POST   | `/`            | Create a book                        |
| POST   | `/with-file`   | Create a book with a content file    |
| PUT    | `/{id}`        | Update a book                        |
| DELETE | `/{id}`        | Archive a book (soft delete)         |
| POST   | `/draft`       | Create an empty draft book           |
| POST   | `/{id}/file`   | Upload/replace the content file      |
| POST   | `/{id}/cover`  | Upload/replace the cover image       |

### Comments — `/api/comments`
| Method | Path                     | Description                       |
|--------|--------------------------|-----------------------------------|
| GET    | `/{id}`                  | Get a comment                     |
| GET    | `/book/{bookId}`         | Comments for a book               |
| GET    | `/book/{bookId}/root`    | Top-level comments for a book     |
| GET    | `/{commentId}/replies`   | Replies to a comment              |
| GET    | `/book/{bookId}/rating`  | Average rating for a book         |
| GET    | `/book/{bookId}/count`   | Comment count for a book          |
| POST   | `/`                      | Add a comment                     |
| PUT    | `/{id}`                  | Edit a comment                    |
| DELETE | `/{id}`                  | Delete a comment                  |

### Interactions — `/api/interactions`
Requires the `X-User-Id` header.

| Method | Path                          | Description                |
|--------|-------------------------------|----------------------------|
| POST   | `/follow/{authorId}`          | Follow an author           |
| DELETE | `/follow/{authorId}`          | Unfollow an author         |
| GET    | `/follow/{authorId}/status`   | Is the user following?     |
| GET    | `/follow/{authorId}/count`    | Follower count             |
| GET    | `/following`                  | Authors the user follows   |
| POST   | `/like/{bookId}`              | Like a book                |
| DELETE | `/like/{bookId}`              | Unlike a book              |
| GET    | `/like/{bookId}/status`       | Is the book liked?         |
| GET    | `/like/{bookId}/count`        | Like count                 |
| GET    | `/liked-books`                | Books the user liked       |
| PUT    | `/progress/{bookId}`          | Update reading progress    |
| GET    | `/progress/{bookId}`          | Reading progress of a book |
| GET    | `/progress`                   | All reading progress       |
| GET    | `/stats`                      | Reading statistics         |

### Drive — `/api/drive`
| Method | Path      | Description           |
|--------|-----------|-----------------------|
| POST   | `/upload` | Upload a file         |
| GET    | `/test`   | Connectivity check    |
