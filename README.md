# Task Manager API

A simple REST API built with [Javalin](https://javalin.io/) — plain Java, no Spring.  
Created as a sample project for an AI-assisted development workshop.

## Tech Stack

- **Java 21**
- **Javalin 6** — lightweight HTTP framework
- **Jackson** — JSON serialization
- **Gradle** (Kotlin DSL) — build system
- **JUnit 5 + AssertJ** — testing

## Build & Run

```bash
# Build and run tests
./gradlew build

# Run the server (starts on port 7070)
./gradlew run
```

## API Endpoints

| Method   | Path            | Description       |
|----------|-----------------|-------------------|
| `GET`    | `/health`       | Health check      |
| `GET`    | `/tasks`        | List all tasks    |
| `GET`    | `/tasks/{id}`   | Get task by ID    |
| `POST`   | `/tasks`        | Create a task     |
| `PUT`    | `/tasks/{id}`   | Update a task     |
| `DELETE` | `/tasks/{id}`   | Delete a task     |

### Example: Create a Task

```bash
curl -X POST http://localhost:7070/tasks \
  -H "Content-Type: application/json" \
  -d '{"title": "Learn Javalin", "description": "Build a REST API"}'
```

### Example: List Tasks

```bash
curl http://localhost:7070/tasks
```

## Project Structure

```
src/main/java/com/workshop/taskmanager/
├── App.java                    # Entry point, route configuration
├── model/
│   ├── Task.java               # Task data model
│   └── TaskStatus.java         # Status enum (TODO, IN_PROGRESS, DONE)
├── repository/
│   └── TaskRepository.java     # In-memory storage (ConcurrentHashMap)
├── service/
│   └── TaskService.java        # Business logic
└── controller/
    └── TaskController.java     # HTTP request handlers
```
