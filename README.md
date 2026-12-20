# DevStudio - Software Company Management System

Spring Boot web application for a software development company. Clients register, send project requests and track the progress of their projects. Administrators approve requests, build project teams, assign tasks to developers and process client tickets by priority.

GitHub repository: https://github.com/zenbothecreator/SoftwareCompany

## Domain

Entities:

- **Person** - abstract base class for Developer and Client (id, name, email).
- **Developer** - specialization, experience, rating, hourly rate, skills.
- **Client** - company, phone, password (stored as a hash).
- **Project** - belongs to a client, has a budget, deadline and status.
- **Task** - work item inside a project, assigned to a developer. Cost = hours * hourly rate.
- **Ticket** - bug report or change request from a client, has a priority.

Relations:

- Client 1:N Project
- Project 1:N Task, Project 1:N Ticket
- Project N:M Developer (project team, table `project_developer`)

Main business rules:

- A new client request has status PENDING. Tasks can be added only after the admin approves the project (ACTIVE).
- The cost of a new task must fit into the remaining project budget.
- One developer can have at most 4 active tasks (`app.max-active-tasks-per-developer`).
- A project with unfinished tasks cannot be completed. Cancelling a project cancels its open tasks and tickets.
- A developer with active tasks cannot be deleted.
- Tickets are processed by priority (CRITICAL, HIGH, NORMAL, LOW), then by creation time.

## Project structure

```
src/main/java/com/example/softwarecompany
  model/        entities and enums
  repository/   repository interfaces
  repository/jdbc/  JdbcTemplate implementations
  service/      business logic
  dto/          forms with validation
  exception/    custom exceptions
  security/     password hashing, login interceptors
  config/       settings and interceptor registration
  web/          MVC controllers (site, client portal, admin panel)
  api/          REST controllers
src/main/resources
  templates/    Thymeleaf pages
  static/       css, js
  application.properties, schema.sql, data.sql
```

## How to run

JDK 27 is required. Maven wrapper is included.

```bash
./mvnw spring-boot:run
```

Open http://localhost:8080

Run tests:

```bash
./mvnw test
```

Demo accounts:

| Page | URL | Login |
|---|---|---|
| Client portal | http://localhost:8080/login | gulnara@bank.kg / client123 |
| Admin panel | http://localhost:8080/admin | admin / admin123 |
| H2 console | http://localhost:8080/h2-console | JDBC URL `jdbc:h2:mem:companyDB`, admin / admin |

All demo clients use the password `client123`. The database is in-memory and is created again from `schema.sql` and `data.sql` on every start.

## Endpoints

### Customer UI

| Method | Path | Description |
|---|---|---|
| GET | `/` | Home page |
| GET | `/team` | Developers list with search and filter |
| GET, POST | `/register` | Registration |
| GET, POST | `/login` | Login |
| POST | `/logout` | Logout |
| GET | `/portal` | Client dashboard |
| GET, POST | `/portal/projects/new`, `/portal/projects` | New project request |
| GET | `/portal/projects/{id}` | Project details |
| POST | `/portal/projects/{id}/tickets` | Send a ticket |
| POST | `/portal/projects/{id}/cancel` | Cancel a pending request |

### Admin panel

| Method | Path | Description |
|---|---|---|
| GET, POST | `/admin/login` | Admin login |
| POST | `/admin/logout` | Admin logout |
| GET | `/admin` | Dashboard |
| GET | `/admin/developers`, `/admin/developers/{id}` | Developers |
| GET, POST | `/admin/developers/new`, `/admin/developers` | Add developer |
| GET, POST | `/admin/developers/{id}/edit`, `/admin/developers/{id}` | Edit developer |
| POST | `/admin/developers/{id}/delete` | Delete developer |
| GET | `/admin/clients` | Clients |
| GET, POST | `/admin/clients/new`, `/admin/clients/{id}/edit` | Add / edit client |
| POST | `/admin/clients/{id}/delete` | Delete client |
| GET | `/admin/projects`, `/admin/projects/{id}` | Projects |
| GET, POST | `/admin/projects/new`, `/admin/projects/{id}/edit` | Add / edit project |
| POST | `/admin/projects/{id}/status?value=` | Change project status |
| POST | `/admin/projects/{id}/members` | Add team member |
| POST | `/admin/projects/{id}/members/{devId}/remove` | Remove team member |
| POST | `/admin/projects/{id}/tasks` | Add task |
| POST | `/admin/projects/{id}/delete` | Delete project |
| GET | `/admin/tasks` | All tasks |
| POST | `/admin/tasks/{id}/status?value=` | Change task status |
| GET | `/admin/tickets` | Ticket queue |
| POST | `/admin/tickets/process-next` | Process the most urgent ticket |
| POST | `/admin/tickets/{id}/assign` | Assign ticket |
| POST | `/admin/tickets/{id}/reject` | Reject ticket |

### REST API

| Method | Path | Description |
|---|---|---|
| GET, POST | `/api/developers` | List / create developers |
| GET, PUT, DELETE | `/api/developers/{id}` | Get / update / delete developer |
| GET | `/api/developers/{id}/tasks` | Developer tasks |
| GET, POST | `/api/clients` | List / create clients |
| GET, PUT, DELETE | `/api/clients/{id}` | Get / update / delete client |
| GET | `/api/clients/{id}/projects` | Client projects |
| GET, POST | `/api/projects` | List / create projects |
| GET, PUT, DELETE | `/api/projects/{id}` | Get / update / delete project |
| PATCH | `/api/projects/{id}/status?value=` | Change project status |
| POST, DELETE | `/api/projects/{id}/members/{developerId}` | Add / remove team member |
| POST | `/api/projects/{id}/tasks` | Add task |
| GET | `/api/tasks`, `/api/tasks/{id}` | Tasks |
| PATCH | `/api/tasks/{id}/status?value=` | Change task status |
| GET | `/api/tickets`, `/api/tickets/queue`, `/api/tickets/{id}` | Tickets |
| POST | `/api/tickets/process-next`, `/api/tickets/{id}/assign`, `/api/tickets/{id}/reject` | Process tickets |
| GET | `/api/stats`, `/api/workload` | Statistics |

Example:

```bash
curl http://localhost:8080/api/developers
curl -X PATCH "http://localhost:8080/api/tasks/3/status?value=IN_PROGRESS"
```

## Technologies

Java 27, Spring Boot 4.2, Spring MVC, JdbcTemplate, H2, Thymeleaf, Bean Validation, JUnit 5.
