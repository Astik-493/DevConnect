# DevConnect — Group C (Spring Boot Lab 01)

## Group Info
- **Group:** Group C
- **Project:** DevConnect Backend (`com.devconnect.DevConnect`)

---

## Tech Stack & Prerequisites
- Java 17+ (project target `java.version=17`)
- Spring Boot `4.1.2` (`spring-boot-starter-webmvc`, `spring-boot-starter-data-jpa`)
- PostgreSQL (`postgresql` JDBC driver)
- Maven Wrapper (`./mvnw`)

---

## Database & Application Setup

1. Ensure PostgreSQL is running on `localhost:5432`.
2. Create the database and user configured in `src/main/resources/application.properties`:
   ```sql
   CREATE USER devconnect_c WITH PASSWORD '1111';
   CREATE DATABASE devconnectc OWNER devconnect_c;
   ```
3. Run the application:
   ```bash
   ./mvnw spring-boot:run
   ```
   Hibernate is configured with `spring.jpa.hibernate.ddl-auto=update`, so tables (`developers`, `skills`, `developer_skills`, `projects`, `project_skills`, `project_members`) are created/updated automatically on startup.

---

## API Endpoints

### Health
| Method | Endpoint | Description | Status Codes |
|---|---|---|---|
| `GET` | `/health` | Basic health check string | `200 OK` |
| `GET` | `/api/v1/status` | Service status metadata | `200 OK` |

### Developers (`/api/v1/developers`)
| Method | Endpoint | Description | Status Codes |
|---|---|---|---|
| `POST` | `/api/v1/developers` | Create a new developer | `201 Created`, `400 Bad Request`, `409 Conflict` |
| `GET` | `/api/v1/developers` | List all developers | `200 OK` |
| `GET` | `/api/v1/developers/{id}` | Get developer by ID | `200 OK`, `404 Not Found` |
| `GET` | `/api/v1/developers/search?skill={skill}` | Search developers by skill (case-sensitive) | `200 OK` |
| `GET` | `/api/v1/developers/{id}/projects` | List projects owned by or including developer as a member | `200 OK`, `404 Not Found` |
| `PUT` | `/api/v1/developers/{id}` | Full replacement of developer mutable fields | `200 OK`, `400 Bad Request`, `404 Not Found`, `409 Conflict` |
| `PATCH` | `/api/v1/developers/{id}` | Partial update of developer fields | `200 OK`, `400 Bad Request`, `404 Not Found`, `409 Conflict` |

### Projects (`/api/v1/projects`)
| Method | Endpoint | Description | Status Codes |
|---|---|---|---|
| `POST` | `/api/v1/projects` | Create a new project | `201 Created`, `400 Bad Request`, `404 Not Found`, `409 Conflict` |
| `GET` | `/api/v1/projects` | List all projects | `200 OK` |
| `GET` | `/api/v1/projects/{id}` | Get project by ID | `200 OK`, `404 Not Found` |
| `GET` | `/api/v1/projects/search?tech={skill}&status={status}&ownerId={id}&name={name}` | Filter projects (`skill` alias also supported for `tech`; skill search is case-insensitive) | `200 OK` |
| `GET` | `/api/v1/projects/developer/{developerId}` | List projects associated with a developer (owner or member) | `200 OK`, `404 Not Found` |
| `PUT` | `/api/v1/projects/{id}` | Full replacement of project mutable fields | `200 OK`, `400 Bad Request`, `404 Not Found`, `409 Conflict` |
| `PATCH` | `/api/v1/projects/{id}` | Partial update of project fields | `200 OK`, `400 Bad Request`, `404 Not Found`, `409 Conflict` |
| `DELETE` | `/api/v1/projects/{id}` | Delete a project by ID | `204 No Content`, `404 Not Found` |

---

## Request & Response DTO Contracts

### Developer DTOs
- **`DeveloperCreateRequest` / `DeveloperReplaceRequest`**
  - `name` (`String`, required)
  - `phoneNumber` (`String`, required, unique)
  - `email` (`String`, required, unique case-insensitively)
  - `bio` (`String`, optional)
  - `city` (`String`, optional)
  - `skills` (`List<String>`, optional — resolved against `skills` table)
  - `linkedInURL` (`String`, optional)
  - `githubInURL` (`String`, optional)
  - `yearsOfExperience` (`Double`, optional)
- **`DeveloperPatchRequest`**
  - Same mutable fields as above, with field-presence tracking.
- **`DeveloperResponse`**
  - `id` (`Long`), `name`, `phoneNumber`, `email`, `bio`, `city`, `skills` (`List<String>`), `linkedInURL`, `githubInURL`, `yearsOfExperience`, `createdAt` (`LocalDateTime`).

### Project DTOs
- **`ProjectCreateRequest` / `ProjectReplaceRequest`**
  - `name` (`String`, required; unique per owner)
  - `description` (`String`, optional)
  - `techStack` (`List<String>`, optional — resolved against `skills` table)
  - `status` (`String`, optional — defaults to `"OPEN"`)
  - `repositoryUrl` (`String`, optional)
  - `liveUrl` (`String`, optional)
  - `ownerId` (`Long`, optional — validated against `developers` table)
  - `memberIds` (`List<Long>`, optional — validated against `developers` table and stored in `project_members`)
- **`ProjectPatchRequest`**
  - Same mutable fields as above, with field-presence tracking.
- **`ProjectResponse`**
  - `id`, `name`, `description`, `techStack` (`List<String>`), `status`, `repositoryUrl`, `liveUrl`, `ownerId`, `owner` (`DeveloperSummaryDTO`: `id`, `name`, `email`), `memberIds` (`List<Long>`), `members` (`List<ProjectMemberSummaryDTO>`: `developerId`, `developerName`, `role`), `createdAt`, `updatedAt`.

### PUT vs PATCH Behavior
- **`PUT` (Full Update):** Replaces all mutable fields with the incoming payload. Omitted optional fields overwrite existing values to `null` (or empty collections for `skills` / `techStack` / `memberIds`), while `id` and `createdAt` are preserved by the server.
- **`PATCH` (Partial Update):** Uses setter-based field tracking (`providedFields`).
  - **Omitted fields** remain unchanged.
  - **Explicit `null` values** on optional fields (`bio`, `city`, `linkedInURL`, `githubInURL`, `yearsOfExperience`, `description`, `repositoryUrl`, `liveUrl`, `ownerId`) clear those fields to `null`; explicit `null` or `[]` on `skills`, `techStack`, or `memberIds` clears those relationships.
  - **Explicit `null` or blank values** on required fields (`name`, `phoneNumber`, `email`, `status`) return `400 Bad Request`.

---

## Verification Checks Performed
Verified against local PostgreSQL (`localhost:5432/devconnectc`) and the running Spring Boot application on port `8080`:
1. Created two developers (`201 Created`) and confirmed duplicate email/phone returns `409 Conflict`.
2. Listed developers (`200 OK`), retrieved by ID (`200 OK`), and verified unknown ID returns `404 Not Found`.
3. Performed matching and non-matching skill searches on `/api/v1/developers/search?skill=...`.
4. Executed `PUT` (verified omitted optional fields cleared) and `PATCH` (verified untouched fields preserved, explicit `null` cleared `githubInURL`, and explicit `null` on `name` returned `400 Bad Request`).
5. Created a project (`201 Created`) linked to owner and member developers; verified duplicate `(name, ownerId)` returns `409 Conflict` and unknown `ownerId` returns `404 Not Found`.
6. Retrieved projects by skill (matching & non-matching), by unknown ID (`404`), and by developer ID via both `/api/v1/developers/{id}/projects` (owner) and `/api/v1/projects/developer/{developerId}` (member).
7. Performed `PUT` and `PATCH` on the project and restarted the Spring Boot application; verified updated Developer and Project state persisted in PostgreSQL (`200 OK`).

### Postman Collection
- Import `postman/DevConnect_Lab01.postman_collection.json` into Postman to run the full request checklist.

### Notes / Incomplete Items
- Automated unit/MockMvc test suites beyond `DevConnectApplicationTests.contextLoads()` are not included (manual/API end-to-end verification was executed against PostgreSQL).
- Authentication, Bean Validation annotations, global `@ControllerAdvice`, and pagination are out of scope for Lab 01.
