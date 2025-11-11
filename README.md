# Task Scheduler

A fullstack Java task scheduler built with **Spring Boot 3**, **Thymeleaf**, **JPA**, and **H2** in-memory database.

## Features

- ✅ Create tasks with two schedule types:
  - **Once** - Run at a specific date/time
  - **Fixed Rate** - Run repeatedly at intervals (in seconds)
- ✅ Enable/disable tasks dynamically
- ✅ Run tasks on demand
- ✅ View last execution time
- ✅ Delete tasks
- ✅ Tasks persist in H2 database and reschedule on app restart
- ✅ Web UI built with Thymeleaf + Bulma CSS

## Quick Start

### Build the project:
```powershell
.\mvnw.cmd -DskipTests package
```

### Run the application:
```powershell
java -jar target/task-scheduler-0.1.0.jar
```

### Open in browser:
- **Web UI**: http://localhost:8080
- **H2 Console**: http://localhost:8080/h2-console
  - JDBC URL: `jdbc:h2:mem:tasksdb`
  - Username: `sa`
  - Password: *(leave empty)*

## Usage

1. **Create a task** using the form at the top
   - Choose schedule type (Once or Fixed Rate)
   - For "Once" tasks, provide a datetime
   - For "Fixed Rate" tasks, provide interval in seconds
2. **Run** - Execute a task immediately (regardless of schedule)
3. **Toggle** - Enable or disable scheduling
4. **Delete** - Remove the task permanently

## Tech Stack

- **Backend**: Spring Boot 3.1.3, Spring Data JPA
- **Frontend**: Thymeleaf, Bulma CSS
- **Database**: H2 (in-memory)
- **Scheduler**: Java `ScheduledExecutorService`
- **Build**: Maven

## Project Structure

```
src/main/java/com/example/taskscheduler/
├── TaskSchedulerApplication.java    # Main app
├── controller/
│   └── TaskController.java          # Web endpoints
├── model/
│   └── Task.java                    # JPA entity
├── repository/
│   └── TaskRepository.java          # JPA repository
└── service/
    └── SchedulerService.java        # Scheduling logic

src/main/resources/
├── application.properties           # Config
└── templates/
    └── index.html                   # Web UI
```

## Notes

- Tasks are stored in-memory; data is lost on restart (use file-based H2 for persistence)
- The scheduler uses a thread pool of 4 threads
- Task execution is currently a simple log + timestamp update (extend `SchedulerService.executeTask` for custom logic)

