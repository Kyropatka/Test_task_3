# Notes App — Test Project

## Short description

A Spring Boot + MongoDB RESTful API for storing and managing everyday notes. The application exposes endpoints to create, update, delete and list notes (paginated), retrieve a note's text separately, and compute per-note statistics (word frequency). No UI — API only.

---

## Functional requirements

* Create notes with the following fields:

  * `id` (generated, e.g. ObjectId)
  * `title` (required)
  * `text` (required)
  * `createdDate` (auto-generated at creation time)
  * `tags` (optional; zero or more values)
* Only allowed tag values: `BUSINESS`, `PERSONAL`, `IMPORTANT`.
* Users must be able to update and delete notes at any time.
* Provide a per-note statistics endpoint that returns a map of unique words and their occurrence counts, sorted descending by count. Words should be normalized (lowercased) and punctuation removed. Example:

  * Given text: `"note is just a note"`
  * Stats: `{ "note": 2, "is": 1, "just": 1, "a": 1 }`
* Do not allow creating notes without `title` or `text`.
* Listing notes returns only `title` and `createdDate` (not the full text).
* Retrieving the note text is done through a separate endpoint.
* Support filtering the note list by `tag`.
* Notes must be sorted newest-first when listed.
* Listing notes must support pagination.

---

## Non-functional requirements

* Provide only a RESTful API (no UI).
* Use MongoDB to store notes.
* Use Spring Boot for the backend.
* Provide Docker + Docker Compose setup and instructions to run the app locally.
* Provide tests for the API and business rules (unit + integration).

---

## Suggested tech stack

* Java 17+
* Spring Boot (latest stable)
* Spring Data MongoDB
* Spring Web
* JUnit 5, Mockito, Spring Boot Test for tests
* Docker, Docker Compose

---

## API Endpoints (examples)

### Create note

**Request**

```
curl -X POST http://localhost:8080/note \
  -H "Content-Type: application/json" \
  -d '{"title":"My note","text":"note is just a note","tag":"BUSINESS"}'
```

**Behavior**

* `title` and `text` are required. Returns `201 Created` with created note metadata (id, title, createdDate, tags).
* If tag is present, it must be one of the allowed values.

---

### Get notes list with pagination

```
curl "http://localhost:8080/note/all?page=0&size=10"
```

* Query params: `page` (0-based), `size`.
* Optional filter: `tag=BUSINESS` to return only notes with that tag.
* Responses contain metadata (page, size, totalItems, totalPages) and items (each item: `id`, `title`, `createdDate`).
* Sorted newest first.

---

### Get note text

```
curl http://localhost:8080/note/text/<id>
```

* Returns the full `text` for the note with the given id.
* `404 Not Found` if note doesn't exist.

---

### Get stats for a note

```
curl http://localhost:8080/note/stats/<id>
```

* Returns a JSON object (or array of `{word, count}` pairs) with unique words and counts sorted descending by count.
* Word normalization: lowercase, remove punctuation, split on whitespace.
* `404 Not Found` if note doesn't exist.

---

### Update note (partial)

```
curl -X PATCH http://localhost:8080/note/update \
  -H "Content-Type: application/json" \
  -d '{"id":"<id>","title":"New title"}'
```

* Only provided fields are updated (partial update / patch semantics).
* `title` or `text` may be updated, but resulting note must still satisfy validation (title not empty, text not empty).

---

### Delete note

```
curl -X DELETE http://localhost:8080/note/<id>
```

* Deletes the note with the specified id. Returns `204 No Content` on success.

Example:

```
curl -X DELETE http://localhost:8080/note/692a2758d1cff0689dafd1d0
```

---

## Data model (example)

```json
{
  "id": "ObjectId",
  "title": "My note",
  "text": "note is just a note",
  "createdDate": "2025-01-13T10:00:00Z",
  "tags": ["BUSINESS"]
}
```

---

## Validation and error responses

* `title` — required, non-blank.
* `text` — required, non-blank.
* `tags` — if present, must be one of: `BUSINESS`, `PERSONAL`, `IMPORTANT`.

**Example error response**

```json
{
  "message": "Validation failed",
  "errors": { "title": "must not be blank" }
}
```

---

## Statistics rules (implementation notes)

* Tokenize text by whitespace and punctuation.
* Normalize to lowercase.
* Treat words as sequences of letters and digits (strip punctuation like `.,;:"'()[]` etc.).
* Count occurrences and sort the result by count descending. For ties, sort lexicographically.

---

## Tests

Required tests:

* Unit tests for validation logic (missing title/text, invalid tag).
* Unit tests for stats calculation (normalization, counting, ordering).
* Integration tests for API endpoints: create, list (with pagination and tag filter), get text, get stats, update, delete.
* Edge cases: very large texts, texts with punctuation, repeated whitespace.

Run tests (Maven example):

```
mvn test
```

---

## Local development and Docker

Provide a `docker-compose.yml` with MongoDB and the application service. Example steps:

1. Set `MONGODB_URI` in `application.properties` or via environment variable.
2. Build the app:

```
mvn clean package
```

3. Run with Docker Compose:

```
docker-compose up --build
```

Include a short `docker-compose.yml` in the repository (service for `mongo` and `app`) and `Dockerfile` for the Spring Boot jar.

---
