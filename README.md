# Volunteer Shift Hub

Lab 03 extends the Lab 02 API for organizer profiles and the volunteer shifts they list. A shift's description contains the assignment and meeting details.

## Build and run

Use JDK 17 or later. From the folder containing `pom.xml`, run the Maven Wrapper. Its first run downloads Maven and any missing dependencies.

Windows PowerShell

```powershell
.\mvnw.cmd clean package
java -jar target/volunteer-shift-hub-0.0.1-SNAPSHOT.jar
```

macOS or Linux

```sh
sh ./mvnw clean package
java -jar target/volunteer-shift-hub-0.0.1-SNAPSHOT.jar
```

The API runs at `http://localhost:8080`.

### Database

H2 stores data in `data/volunteer-shift.mv.db` relative to the working directory. The local username is `sa` with a blank password. Hibernate creates or updates the tables on startup. Restart from the same directory to reuse the database. To run a clean demo, pass `--spring.datasource.url=jdbc:h2:file:./data/lab03-demo` after the JAR path, and reuse that option when restarting.

Lab 03 keeps the Lab 02 entity tables and owner relationship. Existing records can still be read. New validation applies to fields supplied in a write, so a PATCH can leave an omitted Lab 02 field in place even if it exceeds a new limit.

## Endpoints

| Method | Path | Success |
| --- | --- | --- |
| POST | `/api/profiles` | 201 |
| GET | `/api/profiles` | 200, page |
| GET | `/api/profiles/{id}` | 200 |
| PUT | `/api/profiles/{id}` | 200 |
| PATCH | `/api/profiles/{id}` | 200 |
| GET | `/api/profiles/search?tag={tag}` | 200, page |
| POST | `/api/listings` | 201 |
| GET | `/api/listings` | 200, page |
| GET | `/api/listings/{id}` | 200 |
| PUT | `/api/listings/{id}` | 200 |
| PATCH | `/api/listings/{id}` | 200 |
| GET | `/api/listings/search?tag={tag}` | 200, page |
| GET | `/api/listings/by-owner/{ownerId}` | 200, page |

### Pagination and search

The five collection routes accept `page` (zero-based, default `0`) and `size` (1 to 100, default `10`). Search requires a whole tag of 1 to 40 characters after trimming and ignores case. Spring Data filters and paginates in the database, ordered by generated ID ascending.

For example, after creating the sample shift, `GET /api/listings/search?tag=CLEANUP&page=0&size=1` returns a page like this.

```json
{
  "content": [
    {
      "id": 1,
      "title": "Riverside sorting shift",
      "description": "Saturday 09:00 at the east entrance",
      "ownerId": 1,
      "causeTags": ["cleanup"]
    }
  ],
  "page": 0,
  "size": 1,
  "totalElements": 1,
  "totalPages": 1,
  "first": true,
  "last": true
}
```

An out-of-range page has empty `content` and retains the matching totals. With zero matches, `totalElements` and `totalPages` are zero and both flags are true. The owner route returns a 404 for a missing organizer and an empty page for an existing organizer with zero matching shifts.

### Request fields and validation

| Fields | Rules |
| --- | --- |
| `organizationName`, `title` | Nonblank, 2 to 100 characters after trimming |
| `mission`, `description` | Nonblank, 5 to 1,000 characters after trimming |
| `email` | Valid email, up to 254 characters, unique ignoring case |
| `causes`, `causeTags` | 0 to 10 entries, each nonblank and 1 to 40 characters after trimming |
| `ownerId` | Positive integer identifying an existing organizer |

POST and PUT require all editable fields. PUT preserves the generated ID. PATCH preserves omitted fields, accepts `{}` as a no-op, rejects explicit `null`, and accepts `[]` to clear a tag collection. Single-record and write responses use the same DTOs as Lab 02.

Use the requests in [api-checklist.http](api-checklist.http) to create River Cleanup Collective and its Riverside sorting shift, then update one field or try each page and error case.

### Errors

Error responses consistently include `status`, `message`, `path`, and `errors`. The `errors` object maps field or parameter names to details. It is empty for errors such as missing records and duplicate emails.

For `GET /api/listings?page=-1`, the API returns HTTP 400 with:

```json
{
  "status": 400,
  "message": "Request validation failed",
  "path": "/api/listings",
  "errors": { "page": "must be greater than or equal to 0" }
}
```

The global handler logs unexpected failures on the server and returns a generic 500. Unsupported methods and media types retain 405 and 415 respectively.

## Verification

The project was built from a fresh ZIP extraction with the Windows Maven Wrapper and Java 25, targeting Java 17. The automated HTTP run passed 99 requests, covering valid Lab 02 operations, all five paged routes, sorting and distinct filtered totals, empty and out-of-range pages, invalid writes and parameters, duplicate emails, missing resources, malformed input, framework status codes, persistence on restart, and opening a database populated by Lab 02.

To run the simulated 500 test on its own in PowerShell:

```powershell
.\mvnw.cmd '-Dtest=GlobalExceptionHandlerTest' test
```

The test simulates an unexpected service exception through Spring MVC. It checks the status and exact JSON response. A server-side stack trace for the simulated exception is expected during this test.
