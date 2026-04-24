# Support Ticket Management System — State Pattern

## Description

This project implements a support ticket management system using the
**State** design pattern (Gang of Four).

### What problem does the State pattern solve here?

A support ticket moves through several lifecycle stages: it can be opened,
assigned to an agent, placed on hold, resolved, closed, or cancelled.
Without the State pattern, every operation would require a chain of
`if/else` or `switch` statements checking the current status before
deciding what to do — and every time a new state is added, all those
conditionals must be updated.

The State pattern solves this by encapsulating each stage's behaviour in
its own class. The `Ticket` context object holds a reference to the current
state and delegates every action to it. Each state class knows exactly which
transitions are valid from its stage and which are not, printing a clear
error message for illegal operations. Adding a new state requires only a new
class that implements `TicketState` — no existing class needs to change
(Open/Closed Principle).

---

## State Machine

| State        | Allowed actions                                      | Blocked actions                                      |
|--------------|------------------------------------------------------|------------------------------------------------------|
| OPEN         | assign → IN_PROGRESS, cancel → CLOSED                | hold, resume, resolve, close                         |
| IN_PROGRESS  | hold → ON_HOLD, resolve → RESOLVED, cancel → CLOSED  | assign (already assigned), resume, close             |
| ON_HOLD      | resume → IN_PROGRESS, cancel → CLOSED                | assign, hold (already on hold), resolve, close       |
| RESOLVED     | close → CLOSED                                       | assign, hold, resume, resolve (already resolved), cancel |
| CLOSED       | none — terminal state                                | all actions print an error message                   |

---

## Project Structure

```
src/main/java/
└── com/support/
    ├── context/
    │   └── Ticket.java              # Context — holds current state, delegates actions
    ├── state/
    │   └── TicketState.java         # State interface — defines the lifecycle contract
    ├── states/
    │   ├── OpenState.java           # Concrete state — OPEN
    │   ├── InProgressState.java     # Concrete state — IN_PROGRESS
    │   ├── OnHoldState.java         # Concrete state — ON_HOLD
    │   ├── ResolvedState.java       # Concrete state — RESOLVED
    │   └── ClosedState.java         # Concrete state — CLOSED (terminal)
    ├── model/
    │   ├── Priority.java            # Enum — LOW, MEDIUM, HIGH, CRITICAL
    │   └── TicketDTO.java           # Data Transfer Object with toJson()
    ├── service/
    │   └── TicketService.java       # Business logic — creates tickets, dispatches actions
    └── servlet/
        └── TicketServlet.java       # REST API — HTTP entry point mapped to /api/tickets

src/main/webapp/
├── index.html                       # Single-page UI (Spanish labels)
├── style.css                        # Styles
├── app.js                           # Frontend logic (English code, Spanish UI text)
└── WEB-INF/
    └── web.xml                      # Servlet container configuration
```

---

## Class Role Mapping

| Role                  | Class                  |
|-----------------------|------------------------|
| Context               | `Ticket.java`          |
| State interface       | `TicketState.java`     |
| Concrete state — Open | `OpenState.java`       |
| Concrete state — Work | `InProgressState.java` |
| Concrete state — Hold | `OnHoldState.java`     |
| Concrete state — Done | `ResolvedState.java`   |
| Concrete state — End  | `ClosedState.java`     |
| Service layer         | `TicketService.java`   |
| REST API              | `TicketServlet.java`   |

---

## REST API Reference

All endpoints are relative to the application context root.

| Method | URL                  | Description                              |
|--------|----------------------|------------------------------------------|
| GET    | `/api/tickets`       | Returns all tickets (newest first)       |
| GET    | `/api/tickets?id={}` | Returns a single ticket by ID            |
| POST   | `/api/tickets`       | Creates a new ticket                     |
| PUT    | `/api/tickets`       | Performs a lifecycle action on a ticket  |

### POST body
```json
{
  "title":       "Login page not loading",
  "description": "Users cannot access the login page since 09:00.",
  "reportedBy":  "John Doe",
  "priority":    "HIGH"
}
```

### PUT body
```json
{
  "ticketId":   "TKT-000001",
  "action":     "assign",
  "extraParam": "Jane Smith"
}
```

Supported `action` values: `assign`, `hold`, `resume`, `resolve`, `close`, `cancel`.
`extraParam` carries the agent name (assign), hold reason (hold), or resolution text (resolve).
Send an empty string for actions that do not require it.

---

## How to Build

Requires **Java 17** and **Apache Maven 3.6+**.

```bash
mvn clean package
```

The WAR file is generated at:

```
target/support-ticket-state-1.0-SNAPSHOT.war
```

---

## How to Deploy

1. Download and install **Apache Tomcat 9** from https://tomcat.apache.org
2. Copy the generated WAR into Tomcat's `webapps/` directory:

```bash
cp target/support-ticket-state-1.0-SNAPSHOT.war /opt/tomcat/webapps/tickets.war
```

3. Start Tomcat:

```bash
/opt/tomcat/bin/startup.sh
```

4. Open the application in a browser:

```
http://localhost:8080/tickets/
```

---

## Language Notes

- All **backend code** (Java classes, Javadoc, comments, identifiers) is written in **English**.
- All **UI text** visible to the end user (`index.html`, labels, prompts, messages) is written in **Spanish**.
- All **JavaScript** code, variable names, function names, and comments are written in **English**.

---

## Requirements

| Requirement        | Version  |
|--------------------|----------|
| Java               | 17       |
| Maven              | 3.6+     |
| Apache Tomcat      | 9.x      |
| Servlet API        | 4.0.1    |
| Browser            | Any modern browser with ES2020+ support |
