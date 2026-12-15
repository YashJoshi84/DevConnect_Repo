# DevConnect – Lab 01

**Group:** A (starter: `github.com/ayushsharmasst/DevConnect-2`)

A Spring Boot REST API for developers and their projects. Both modules use DTOs at the
API boundary. Controllers handle HTTP only, services map between DTOs and entities, and
repositories persist through Spring Data JPA (PostgreSQL).

## Setup

Requirements: Java 17+, PostgreSQL. Maven comes with the project through `./mvnw`.

1. Create a database and user (any names work; these match the defaults):
   ```sql
   CREATE USER devconnect_a WITH PASSWORD '<choose-a-password>';
   CREATE DATABASE devconnecta OWNER devconnect_a;
   ```
2. Provide the password through an environment variable. No credentials are committed:
   ```bash
   export DB_PASSWORD=<choose-a-password>
   # optional overrides
   export DB_URL=jdbc:postgresql://localhost:5432/devconnecta
   export DB_USERNAME=devconnect_a
   ```
3. Run: `./mvnw spring-boot:run`. Hibernate (`ddl-auto=update`) creates the tables.
   Check that it started with `GET http://localhost:8080/health`.

## Endpoints

| Method | Path | Body | Success | Errors |
|---|---|---|---|---|
| POST | `/api/v1/developers` | CreateDeveloperRequestDTO | 201 + `Location` | 400, 409 |
| GET | `/api/v1/developers` | – | 200 (`[]` if none) | – |
| GET | `/api/v1/developers/{id}` | – | 200 | 404 |
| PUT | `/api/v1/developers/{id}` | ReplaceDeveloperRequestDTO | 200 | 400, 404, 409 |
| PATCH | `/api/v1/developers/{id}` | PatchDeveloperRequestDTO | 200 | 400, 404, 409 |
| GET | `/api/v1/developers/search?skill=Java` | – | 200 (`[]` if no match) | 400 if `skill` missing |
| POST | `/api/v1/projects` | CreateProjectRequestDTO | 201 + `Location` | 400, 404 (owner), 409 |
| GET | `/api/v1/projects` | – | 200 (`[]` if none) | – |
| GET | `/api/v1/projects/{id}` | – | 200 | 404 |
| PUT | `/api/v1/projects/{id}` | ReplaceProjectRequestDTO | 200 | 400, 404, 409 |
| PATCH | `/api/v1/projects/{id}` | PatchProjectRequestDTO | 200 | 400, 404, 409 |
| GET | `/api/v1/projects/search?skill=React` | – | 200 (`[]` if no match) | 400 if `skill` missing |
| GET | `/api/v1/projects/developers/{developerId}` | – | 200 (`[]` if none) | 404 (unknown developer) |

- **404**: the id in the path is unknown, or a referenced `ownerId` does not exist.
- **409**:
  - for developers, the email or phone number is already used by another developer;
  - for projects, the same owner already has a project with that title (case-insensitive).
- Error bodies include a `message`, e.g. `"Developer not found with id 99"`.
- Skill search is case-insensitive and returns each developer or project once.
- Projects by developer returns the projects the developer **owns** (`Project.owner`) or is a
  **member** of (`ProjectMember.developer`), each once.

## Request / response fields

`id`, `createdAt` and `updatedAt` are set by the server and are never accepted in requests.

### Developer requests

| Field | Create (POST) | Replace (PUT) | Patch (PATCH) |
|---|---|---|---|
| `name` | required, 2–100 chars | required | optional |
| `email` | required, valid email, unique | required, unique | optional, unique |
| `phoneNumber` | required, E.164 (`+919876543210`), unique | required, unique | optional, unique |
| `bio` | required, ≤255 chars | required | optional |
| `yearsOfExperience` | required, 0–60 | required | optional |
| `githubUrl`, `linkedInUrl` | optional URL | optional (omitted → cleared) | optional |
| `skills` | optional list of skill names | optional (omitted → cleared) | optional (list replaces skills; `[]` clears them) |

Skill names are matched to existing skills case-insensitively. Unknown names are created
with the category `General`, and duplicate names in one request are ignored.

**Developer response:** `id, name, email, phoneNumber, bio, yearsOfExperience, githubUrl,
linkedinUrl, skills (names, sorted), activeProjectCount (projects owned), createdAt, updatedAt`.

### Project requests

| Field | Create (POST) | Replace (PUT) | Patch (PATCH) |
|---|---|---|---|
| `projectTitle` | required, ≤200 chars | required | optional |
| `description` | required, ≤255 chars | required | optional |
| `ownerId` | required, existing developer id | required | optional (changes owner) |
| `techStack` | optional list of skill names | optional (omitted → cleared) | optional (list replaces stack; `[]` clears it) |
| `githubUrl` | optional URL | optional (omitted → cleared) | optional |

**Project response:** `id, projectTitle, description, techStack (names, sorted),
owner {id, name}, githubUrl, memberCount, createdAt`. The owner is a bounded summary, not the
nested entity, so the JSON contains no recursive relationships.

### PUT vs PATCH and null handling

- **PUT** replaces the whole editable resource. Required fields must be present, and optional
  fields that are left out are cleared.
- **PATCH** changes only the fields sent. **A field that is omitted or sent as explicit `null`
  stays unchanged**, so PATCH cannot clear a value; use PUT to clear one. Validation still
  applies to the values that are sent.

## Checks performed

All checks were run with curl against a local PostgreSQL database. The same requests are in
`postman/DevConnect.postman_collection.json`: import it and run it in order against an empty
database.

- Created two developers (201), retrieved one by id, listed both (200).
- Duplicate email on create → 409; invalid body → 400; unknown id on GET/PUT → 404.
- PUT on a developer replaced every field. PATCH `{"bio": ...}` changed only `bio`; the
  other fields (including `githubUrl` and the skills) were unchanged and `updatedAt` advanced.
- PATCH to another developer's email → 409.
- Skill search `java` matched developers with `Java` (case-insensitive); `COBOL` → `[]`.
- Created projects (201); duplicate title for the same owner (different case) → 409;
  unknown `ownerId` → 404; PUT and PATCH on projects behaved as described above; PATCH that
  would clash with another project's title → 409.
- Project skill search with matching and non-matching skills.
- Projects by developer: returns owned projects and projects joined as a member; a developer
  who both owns and is a member of a project gets it **once**; unknown developer → 404.
- Restarted the application: all records were still there (persisted in PostgreSQL).
- Response JSON contains only the DTO fields, with no entity graphs or recursion.
- `./mvnw test` passes (context-load test).

## Notes / incomplete work

- There are no endpoints for managing project members or skills (the lab does not require
  them). Skills are created through the developer/project skill lists. Members were inserted
  directly in the database to test the projects-by-developer query.
- Bean Validation annotations are present on the request DTOs. There is no global exception
  handler: 404/409 come from `@ResponseStatus` exceptions, and Spring Boot's default error body
  handles 400.
