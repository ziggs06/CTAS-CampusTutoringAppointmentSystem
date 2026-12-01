-- CTAS schema. Executed on startup; every statement is idempotent.
-- Foreign keys are switched on per connection by the Database class.

CREATE TABLE IF NOT EXISTS student (
    student_number INTEGER PRIMARY KEY
        CHECK (student_number BETWEEN 100000 AND 999999),
    name           TEXT NOT NULL CHECK (length(trim(name)) > 0),
    programme      TEXT NOT NULL CHECK (length(trim(programme)) > 0),
    year_of_study  INTEGER NOT NULL CHECK (year_of_study BETWEEN 1 AND 4)
);

CREATE TABLE IF NOT EXISTS tutor (
    id                       INTEGER PRIMARY KEY CHECK (id BETWEEN 1 AND 999999),
    name                     TEXT NOT NULL CHECK (length(trim(name)) > 0),
    subject_area             TEXT NOT NULL CHECK (length(trim(subject_area)) > 0),
    max_appointments_per_day INTEGER NOT NULL
        CHECK (max_appointments_per_day BETWEEN 1 AND 5)
);

CREATE TABLE IF NOT EXISTS appointment (
    id         INTEGER PRIMARY KEY AUTOINCREMENT,
    tutor_id   INTEGER NOT NULL REFERENCES tutor(id) ON DELETE RESTRICT,
    student_id INTEGER NOT NULL REFERENCES student(student_number) ON DELETE RESTRICT,
    subject    TEXT NOT NULL CHECK (length(trim(subject)) > 0),
    status     TEXT NOT NULL DEFAULT 'Booked'
               CHECK (status IN ('Booked','Completed','Cancelled','Missed')),
    date       TEXT NOT NULL
               CHECK (date GLOB '[0-9][0-9][0-9][0-9]-[0-9][0-9]-[0-9][0-9]'),
    time_slot  TEXT NOT NULL
               CHECK (time_slot IN ('08:00-09:00','09:00-10:00','10:00-11:00',
                                    '11:00-12:00','13:00-14:00','14:00-15:00'))
);

-- Only Booked rows compete for a slot, so a cancelled slot can be re-booked.
CREATE UNIQUE INDEX IF NOT EXISTS ux_tutor_slot
    ON appointment(tutor_id, date, time_slot) WHERE status = 'Booked';
CREATE UNIQUE INDEX IF NOT EXISTS ux_student_slot
    ON appointment(student_id, date, time_slot) WHERE status = 'Booked';
CREATE INDEX IF NOT EXISTS ix_appointment_tutor_date ON appointment(tutor_id, date);
