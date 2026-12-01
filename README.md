# Campus Tutoring Appointment System (CTAS)

A desktop app for booking and managing campus tutoring sessions. It started as a console project and was rebuilt
as a **JavaFX** GUI backed by a **SQLite** database accessed through **JDBC** with prepared statements.

![Appointments](docs/screenshots/appointments.png)

| Booking | Reports |
|---|---|
| ![Booking](docs/screenshots/booking.png) | ![Reports](docs/screenshots/reports.png) |

## Features

- Register students and tutors, with validation on every field
- Book appointments by student, tutor, subject, date and time slot
- Mark appointments **Completed**, **Missed** or **Cancelled** (final once changed)
- Filter and search appointments; colour-coded statuses
- Reports: totals per status, completion rate, pie chart
- Data persists between runs; **File → Load sample data** fills the app with a demo set

### Business rules
- A student can have at most **2 booked** appointments
- A student can't be in two sessions at the same date and time
- A tutor can't be double-booked, and can't exceed their **max sessions per day**
- No bookings in the past (the date picker disables past days; the service enforces it too)
- Cancelled sessions free the slot for re-booking

## Tech stack

Java 21 · JavaFX 21 (FXML) · SQLite via `sqlite-jdbc` · Maven · JUnit 5

## Run it

Requires JDK 21+ and Maven.

```bash
git clone <your-repo-url>
cd CTAS-CampusTutoringAppointmentSystem
mvn javafx:run
```

Run the tests: `mvn test`

Build a runnable jar: `mvn package` then `java -jar target/ctas-1.0.0-all.jar`
(the jar bundles the JavaFX natives of the OS it was built on).

The database file is created automatically at `~/.ctas/ctas.db`. Use `-Dctas.db=/some/path.db` to change it.

## Architecture

```
UI (JavaFX controllers + FXML)  ->  Service (business rules, transactions)  ->  DAO (prepared statements)  ->  SQLite
```

```
src/main/java/com/ctas/
├── model/      Student, Tutor, Appointment (self-validating), AppointmentView, TimeSlots
├── db/         Database (connections, transactions, schema init), SqlErrors (SQLException -> friendly message)
├── dao/        StudentDao, TutorDao, AppointmentDao
├── service/    CtasService (all business rules), Report, SampleData
├── exception/  CtasException > ValidationException, DataAccessException
└── ui/         MainApp, controllers, Dialogs, AppContext
src/main/resources/db/schema.sql      the database schema
src/main/resources/com/ctas/ui/*.fxml the screens
```

### Database

```mermaid
erDiagram
    STUDENT ||--o{ APPOINTMENT : books
    TUTOR   ||--o{ APPOINTMENT : teaches
    STUDENT { int student_number PK  text name  text programme  int year_of_study }
    TUTOR   { int id PK  text name  text subject_area  int max_appointments_per_day }
    APPOINTMENT { int id PK  int tutor_id FK  int student_id FK  text subject  text status  text date  text time_slot }
```

Rules are enforced twice: in Java for friendly messages, and in the database as a safety net:
`CHECK` constraints on ranges, statuses and time slots; foreign keys (`ON DELETE RESTRICT`);
and **partial unique indexes** (`WHERE status = 'Booked'`) that make double-booking impossible
while still allowing a cancelled slot to be re-booked. See [`schema.sql`](src/main/resources/db/schema.sql).

### Error handling

Lower layers throw, the UI catches at the edge. `SQLException` never leaves the `db`/`dao` layer:
it is translated into a `DataAccessException` with a user-friendly message (original cause kept for the log).
Business-rule failures are `ValidationException`s. Controllers wrap every action in `Dialogs.guard(...)`,
which shows the message in a dialog and logs technical details. Each service operation runs in a single
transaction (`BEGIN IMMEDIATE`), so a rule check and its write can't be separated by another change.

### Tests

JUnit 5 tests cover model validation, every booking rule, status transitions, reports, persistence,
and the database-level safety nets (unique index, foreign key, rollback) using a temporary SQLite file.

## License

MIT
