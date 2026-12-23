# Volunteer Shift Hub

A Spring Boot REST API for organizer profiles and volunteer shifts. A shift has one organizer, and an organizer can list several shifts. The shift description is free text for the assignment and meeting details.

## Run locally

Use JDK 17 or later. Open the folder containing `pom.xml`. The Maven Wrapper downloads Maven 3.9.11 on its first run.

In Windows PowerShell:

```powershell
.\mvnw.cmd clean package
java -jar target/volunteer-shift-hub-0.0.1-SNAPSHOT.jar
```

On macOS or Linux:

```sh
sh ./mvnw clean package
java -jar target/volunteer-shift-hub-0.0.1-SNAPSHOT.jar
```

The API listens at `http://localhost:8080`. For development, run `.\mvnw.cmd spring-boot:run` on Windows or `sh ./mvnw spring-boot:run` on macOS and Linux.

### Database

The application uses file-backed H2. Hibernate creates or updates the tables at startup. The database defaults to `data/volunteer-shift.mv.db` relative to the working directory, with local username `sa` and an empty password. Start the app from the same directory on subsequent runs to read the same records. For a separate demo database, add `--spring.datasource.url=jdbc:h2:file:./data/demo` after the JAR path and reuse that argument when restarting.

The application uses generated numeric IDs. The database enforces unique organizer emails and a foreign key from each shift to its organizer. Organizer causes and shift cause tags are stored in separate collection tables.

## API routes

| Method | Path | Success |
| --- | --- | --- |
| POST | `/api/profiles` | 201 |
| GET | `/api/profiles` | 200 |
| GET | `/api/profiles/{id}` | 200 |
| PUT | `/api/profiles/{id}` | 200 |
| PATCH | `/api/profiles/{id}` | 200 |
| GET | `/api/profiles/search?tag={tag}` | 200 |
| POST | `/api/listings` | 201 |
| GET | `/api/listings` | 200 |
| GET | `/api/listings/{id}` | 200 |
| PUT | `/api/listings/{id}` | 200 |
| PATCH | `/api/listings/{id}` | 200 |
| GET | `/api/listings/search?tag={tag}` | 200 |
| GET | `/api/listings/by-owner/{ownerId}` | 200 |

Both search routes use `tag` and match a complete tag regardless of case. Empty lists, searches with no matches, and existing organizers with no shifts return `[]`. Invalid input returns 400, an unknown record or organizer returns 404, and a conflicting organizer email returns 409.

## DTOs and updates

| Resource | Writable fields | Additional response field |
| --- | --- | --- |
| Organizer profile | `organizationName`, `email`, `mission`, `causes` | `id` |
| Volunteer shift | `title`, `description`, `ownerId`, `causeTags` | `id` |

Each resource uses separate create, replace, patch, and response DTOs. `ownerId` is the organizer's numeric ID. Services map persisted entities to response DTOs.

- POST and PUT require every writable field. PUT replaces the writable state and preserves the generated ID.
- PATCH updates supplied fields and keeps omitted fields. Explicit JSON `null` returns 400 for any writable field. An empty object is accepted. Send an empty array in `causes` or `causeTags` to clear that collection.
- PUT or PATCH can transfer a shift to another existing organizer. Omitting `ownerId` from a PATCH preserves the current owner.
- Text fields must contain text, IDs must be positive integers, and email must be valid. Emails are stored in lowercase. Causes and cause tags are trimmed, lowercased, deduplicated, and returned in sorted order.
- Organization names allow 120 characters, email 254, titles 160, and missions and descriptions 2,000 each. Each collection accepts up to 20 entries of up to 80 characters each. The email and tag limits also apply after lowercase normalization.

## Lab example

Send this JSON to `POST /api/profiles` with `Content-Type: application/json`.

```json
{
  "organizationName": "River Cleanup Collective",
  "email": "river-team@example.test",
  "mission": "Organizes riverside cleanups",
  "causes": ["environment"]
}
```

Send this JSON to `POST /api/listings` with the ID returned for the organizer.

```json
{
  "title": "Riverside sorting shift",
  "description": "Saturday 09:00 at the east entrance",
  "ownerId": 1,
  "causeTags": ["cleanup"]
}
```

Run `GET /api/profiles/search?tag=ENVIRONMENT`, `GET /api/listings/search?tag=CLEANUP`, and `GET /api/listings/by-owner/1` using the organizer's actual ID. A PATCH to the shift's ID with `{"description":"Saturday 10:00 at the east entrance"}` changes the meeting details while preserving the title, organizer, and tags.

## Verification

[api-checklist.http](api-checklist.http) includes requests and expected outcomes for both resources. Run it in an HTTP client that supports `.http` files or copy the requests into Postman. Use a fresh demo database and update the ID variables from the creation responses.

The project was built from a fresh ZIP extraction using the Windows Maven Wrapper with Java 25, targeting Java 17. The packaged app passed 74 HTTP checks against a fresh H2 database.

| Area | Result |
| --- | --- |
| Both resources | Created, listed, fetched, replaced, patched, and searched organizers and shifts. Responses contained the expected DTO fields and generated IDs. |
| Updates | Full PUT preserved IDs. A one-field PATCH preserved the remaining fields. Explicit null returned 400, and empty collections cleared causes or cause tags. |
| Lookups | Mixed-case whole tags matched distinct records. Partial or missing tags returned empty arrays. Multiple shifts could belong to one organizer. Moving a shift updated both organizers' results. |
| Errors | Invalid inputs returned 400. Missing records and organizers returned 404. Case-insensitive duplicate emails returned 409 on create and update, including concurrent creates using the same email. |
| Restart | A fresh JVM recovered the organizer, shifts, updated fields, tags, and ownership from the same database file. |

