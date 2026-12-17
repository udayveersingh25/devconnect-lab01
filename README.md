# DevConnect – Spring Boot Lab 01 (Group A)

Developer and Project REST API built with Spring Boot 4, Spring Data JPA and PostgreSQL.
Request/response DTOs are used at every controller boundary; entities never leave the service layer.

Layers: `controller` → `service` (interfaces + `service/Impl`, DTO mapping) → `repository` (JpaRepository) → `model` (entities).

## Setup

Requirements: Java 17 or newer (tested with OpenJDK 21), PostgreSQL (tested with 17), no global Maven needed (`./mvnw`).

1. Create the database user and database named in `application.properties`
   (choose your own password; it is never committed):

   ```sql
   CREATE ROLE devconnect_a LOGIN PASSWORD '<your-password>';
   CREATE DATABASE devconnecta OWNER devconnect_a;
   ```

2. Put the password in a file named `application-local.properties` in the project root
   (next to `pom.xml`). This file is listed in `.gitignore`:

   ```properties
   spring.datasource.password=<your-password>
   ```

   `application.properties` imports it with
   `spring.config.import=optional:file:./application-local.properties`.
   Alternatively set the environment variable `SPRING_DATASOURCE_PASSWORD`.

3. Run from the project root: `./mvnw spring-boot:run`. The app listens on `http://localhost:8080`.
   Tables are created by Hibernate (`ddl-auto=update`), so data is kept between restarts.

## Endpoints

Base URL: `http://localhost:8080/api/v1`

| Method | Path | Body | Success | Errors |
|---|---|---|---|---|
| POST | `/developers` | CreateDeveloperRequestDTO | 201 developer | 400 invalid, 409 duplicate email/phone |
| GET | `/developers` | – | 200 list (may be `[]`) | – |
| GET | `/developers/{id}` | – | 200 developer | 404 |
| GET | `/developers/search?skill=Java` | – | 200 list (may be `[]`) | 400 if `skill` missing |
| PUT | `/developers/{id}` | UpdateDeveloperRequestDTO | 200 developer | 400 required field missing, 404, 409 |
| PATCH | `/developers/{id}` | PatchDeveloperRequestDTO | 200 developer | 404, 409 |
| POST | `/projects` | CreateProjectRequestDTO | 201 project | 400 required field missing, 404 owner not found, 409 duplicate title |
| GET | `/projects` | – | 200 list (may be `[]`) | – |
| GET | `/projects/{id}` | – | 200 project | 404 |
| GET | `/projects/search?skill=Docker` | – | 200 list (may be `[]`) | 400 if `skill` missing |
| GET | `/projects/developers/{developerId}` | – | 200 list (may be `[]`) | 404 developer not found |
| PUT | `/projects/{id}` | UpdateProjectRequestDTO | 200 project | 400, 404 (project or owner), 409 |
| PATCH | `/projects/{id}` | PatchProjectRequestDTO | 200 project | 404 (project or owner), 409 |

Error responses use Spring Boot's default error body (`timestamp`, `status`, `error`, `message`, `path`).
404/409/400 come from service exceptions annotated with `@ResponseStatus` (no global exception handler).

## Request / response fields

### Developer

**CreateDeveloperRequestDTO** (POST): `name`*, `email`*, `phoneNumber`* (E.164, e.g. `+919876543210`), `bio`*,
`githubUrl`, `linkedInUrl`, `yearsOfExperience`*, `skills` (list of skill names).
`*` = required; checked by the Bean Validation annotations that were already on this DTO in the starter.

**UpdateDeveloperRequestDTO** (PUT, full replacement): same fields. `name`, `email`, `phoneNumber`, `bio` are required.
Optional fields that are left out are set to `null`; `skills` left out becomes an empty list.

**PatchDeveloperRequestDTO** (PATCH): same fields, all optional.

**DeveloperResponseDTO**: `id`, `name`, `email`, `phoneNumber`, `bio`, `yearsOfExperience`, `githubUrl`, `linkedinUrl`,
`skills` (sorted names), `activeProjectCount` (number of projects owned), `createdAt`, `updatedAt`.

### Project

**CreateProjectRequestDTO** (POST): `projectTitle`*, `description`*, `ownerId`* (existing developer id), `githubUrl`, `techStack` (skill names).

**UpdateProjectRequestDTO** (PUT): same fields and required fields. `githubUrl` left out is set to `null`; `techStack` left out becomes empty.

**PatchProjectRequestDTO** (PATCH): same fields, all optional. A new `ownerId` must exist.

**ProjectResponseDTO**: `id`, `projectTitle`, `description`, `githubUrl`, `owner` (`{id, name}` summary), `techStack` (sorted names), `createdAt`.
Members are not exposed and there is no nested entity graph.

### Rules

- `id`, `createdAt` and `updatedAt` are server-controlled; values sent in a body are ignored.
- **PATCH and null:** a field that is omitted **or** sent as `null` is left unchanged. Explicit `null` cannot clear a
  value; use PUT for that. A sent `skills`/`techStack` list replaces the whole list.
- **Skills:** sent as names. Matching is case-insensitive and an existing skill is reused; unknown names are created with category `General`.
  Duplicate names in one request are ignored.
- **Duplicates (409):** developer email and phone number must be unique; one owner cannot have two projects with the same title (case-insensitive).
- **Search** is case-insensitive on the skill name and returns each developer/project once (`DISTINCT`).
- **Projects by developer** returns projects the developer owns (`Project.owner`) or is a member of (`ProjectMember.developer`), each once.

## Checks performed (17 Dec 2026, local PostgreSQL 17.12, OpenJDK 21)

All run against the running app over HTTP with a Python script; results were checked automatically.

- 58/58 endpoint checks passed on the final run (the first run was 57/58, see below). They cover, for both modules:
  create, list, get by id, PUT, PATCH (untouched fields unchanged, explicit `null` ignored), search with matching
  (case-insensitive) and non-matching skills, projects by developer, unknown ids (404) on every by-id endpoint,
  duplicate email/phone/title (409), missing required fields (400), unknown owner id (404), client-sent `id`/`createdAt` ignored,
  `createdAt` preserved and `updatedAt` changed on update, and the exact set of JSON fields in each response.
- Restart: 4 records fetched before and after stopping and restarting the app were identical (4/4).
- Membership path of projects-by-developer: two `project_members` rows were inserted directly with SQL (the API has no
  member endpoint). A member-only developer got the project, and an owner who is also a member got it once (2/2).
- The 26 requests in the Postman collection were sent in order by a small script with the expected status codes: 26/26.
  The collection was not opened in the Postman app itself.
- `./mvnw test` (the starter's context-load test): 1 test, 0 failures.

First run result: 57/58. The 404 status was right but the error body had no message; fixed by setting
`spring.web.error.include-message=always` (Spring Boot 4 name of the property).

## Postman

Import `DevConnect.postman_collection.json`. Run it top to bottom on an empty database; create requests store ids in
collection variables (`developerId`, `developer2Id`, `projectId`). On a database that already has these sample emails or
titles, the create requests return 409.

## Incomplete / limitations

- There is no endpoint to add project members or create skills on their own (not required by the lab). Skills are created through
  developer/project requests, and members could only be tested by inserting rows with SQL.
- PATCH cannot set a field to `null` (documented rule above).
- PUT/PATCH and project requests do not validate formats (email, URL, phone) because no new Bean Validation was added.
  Only required fields are checked.
- The starter's old database password is still present in earlier commits of the Git history. It is not used by this setup.
