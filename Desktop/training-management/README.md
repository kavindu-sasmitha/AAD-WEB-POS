# Training Nomination Registry — Task 1 (Duplicate Nominations) + Task 2 (Limited Capacity & Waiting List)

A Spring Boot backend + a plain HTML/JS frontend (served by Spring Boot itself)
that solves two problems described in the exam brief:
- **Task 1** — the same officer being nominated by more than one department
  for the same training programme.
- **Task 2** — a training programme receiving more valid nominations than it
  has seats for, and the coordinator having to manually decide who gets in
  and manage a separate waiting list.

## How duplicates are handled

**1. Identify** — every nomination submission is checked against existing
confirmed nominations for that training programme. If an officer is already
confirmed (nominated by another department), the new attempt is logged in a
`duplicate_attempts` audit table with both department names and a timestamp,
and returned in the API response so it's visible immediately — instead of a
coordinator manually comparing Excel sheets from every department.

**2. Prevent** — the `nominations` table has a database-level unique
constraint on `(training_programme_id, officer_id)`, so it's physically
impossible for two CONFIRMED rows to exist for the same officer + training,
no matter which department submits or in what order. The service layer
checks this before inserting, so a clear message is returned instead of a
raw DB error.

Officers are matched by a unique `employeeNo`, not by name — two officers
can share a display name (e.g. "A. Perera"), so name alone isn't a safe key.

## How limited capacity & the waiting list are handled (Task 2)

Every valid nomination (i.e. one that already passed the Task 1 duplicate
check) is processed **strictly in the order it was received**:

- If a seat is still free (`confirmedCount < maxParticipants`) the nomination
  is **CONFIRMED** immediately.
- Once capacity is full, every further valid nomination is **WAITLISTED**
  instead — never rejected outright.
- This ordering holds both across separate submissions (an earlier import
  fills seats before a later one) and *within* a single submission (if a
  department ticks 5 officers against 3 free seats, the first 3 in the list
  get the seats and the other 2 are waitlisted).
- If a **CONFIRMED** nomination is cancelled, the officer who has been
  waiting the longest (the earliest `nominatedAt`, with `id` as a tiebreaker
  for same-instant batch entries — a strict FIFO queue) is **automatically
  promoted** to CONFIRMED. Nothing needs to be done manually.
- Cancelling a **WAITLISTED** nomination simply removes them from the queue
  (a withdrawal) — everyone behind them keeps their relative position.

The `nominations` table already has a status column; `NominationStatus` was
extended from just `CONFIRMED` to `CONFIRMED | WAITLISTED | CANCELLED`. The
existing Task 1 unique constraint on `(training_programme_id, officer_id)`
still applies, so a `CANCELLED` row for an officer is reactivated (its status
and department updated) rather than inserted as a new row if that officer is
nominated again for the same training.

## Requirements

- Java 17+
- Maven 3.8+ (or use the included `mvnw` if you add one — this project
  assumes you have Maven installed)
- Internet access on first run (Maven needs to download dependencies)

## How to run

```bash
cd training-management
mvn spring-boot:run
```

Then open **http://localhost:8080** in your browser. The app seeds sample
data on startup:
- 4 departments (Finance, Administration, IT, HR)
- 8 officers
- 2 training programmes

Uses MySQL (`jdbc:mysql://localhost:3306/trainingdb`, user `root`). Make sure
a MySQL server is running locally — the database `trainingdb` is created
automatically if it doesn't exist, but the schema is dropped and recreated
every time you restart the app (`ddl-auto=create-drop`), so no data persists
between restarts. Update the username/password in `application.properties`
to match your local MySQL setup.

## Try the duplicate scenario yourself

1. Open the app, pick a training programme (or create a new one).
2. Under "Submit nominations", pick **Finance Division**, tick **A. Perera**,
   click "Submit nomination list" → confirmed.
3. Change the department to **Administration Division**, tick **A. Perera**
   again, submit → this time it's blocked and logged as a duplicate, with a
   message naming both departments. It also shows up in the "Duplicate
   attempts blocked" table on the right, which persists as an audit trail.

## Try the waiting-list scenario yourself

1. Create a training programme with **Maximum participants: 2** (small on
   purpose, to see the effect quickly).
2. Submit a nomination list of 3 officers from one department → the first 2
   (in the order you ticked them) show as **Confirmed**, the 3rd shows as
   **Waitlisted (#1)** in the result panel and in the "Waiting list" table.
3. Click **Cancel** next to one of the confirmed officers → the waitlisted
   officer is automatically promoted to Confirmed, and you'll see a message
   naming who was promoted.

## API endpoints

| Method | Path | Purpose |
|---|---|---|
| GET/POST | `/api/departments` | list / create departments |
| GET/POST | `/api/officers` | list / create officers |
| GET | `/api/officers/by-department/{id}` | officers in one department |
| GET/POST | `/api/trainings` | list / create training programmes |
| GET | `/api/trainings/{id}` | one training programme + confirmed/waitlist counts |
| POST | `/api/trainings/{id}/nominations/import` | a department submits a nomination list (duplicates identified/prevented, seats allocated FIFO, overflow waitlisted) |
| GET | `/api/trainings/{id}/nominations` | confirmed nominations for a training |
| GET | `/api/trainings/{id}/nominations/waitlist` | waiting list for a training, in FIFO order with queue position |
| DELETE | `/api/trainings/{id}/nominations/{nominationId}` | cancel a nomination; auto-promotes the next waitlisted officer if a confirmed seat was freed |
| GET | `/api/trainings/{id}/duplicates` | audit log of blocked duplicate attempts |

## Project structure

```
src/main/java/com/gov/training/
  model/        JPA entities (Department, Officer, TrainingProgramme, Nomination, DuplicateAttempt)
  repository/   Spring Data JPA repositories
  service/      NominationService (core duplicate logic), TrainingService
  controller/   REST controllers
  dto/          Request/response objects
  exception/    Global error handling
  config/       DataSeeder (sample data on startup)
src/main/resources/
  application.properties
  static/       index.html, css/style.css, js/app.js (frontend)
```
