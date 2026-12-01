package com.ctas.model;

import com.ctas.exception.ValidationException;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class ModelValidationTest {

    @Test
    void studentRejectsBadValues() {
        assertThrows(ValidationException.class, () -> new Student(99999, "A", "BSc", 1));
        assertThrows(ValidationException.class, () -> new Student(100000, "  ", "BSc", 1));
        assertThrows(ValidationException.class, () -> new Student(100000, "A", "", 1));
        assertThrows(ValidationException.class, () -> new Student(100000, "A", "BSc", 5));
    }

    @Test
    void studentTrimsText() {
        Student s = new Student(100000, "  Ann  ", " BSc ", 4);
        assertEquals("Ann", s.getName());
        assertEquals("BSc", s.getProgramme());
    }

    @Test
    void tutorRejectsBadValues() {
        assertThrows(ValidationException.class, () -> new Tutor(0, "T", "Math", 3));
        assertThrows(ValidationException.class, () -> new Tutor(1, "T", " ", 3));
        assertThrows(ValidationException.class, () -> new Tutor(1, "T", "Math", 6));
        assertThrows(ValidationException.class, () -> new Tutor(1, "T", "Math", 0));
    }

    @Test
    void appointmentNormalizesStatusAndAllowsPastDates() {
        // past dates must be loadable (Completed/Missed rows from the database)
        Appointment a = new Appointment(1, 1, 100000, "Math", "completed", LocalDate.of(2020, 1, 1), "08:00-09:00");
        assertEquals("Completed", a.getStatus());
        assertFalse(a.isBooked());
    }

    @Test
    void appointmentRejectsBadValues() {
        LocalDate d = LocalDate.now();
        assertThrows(ValidationException.class, () -> new Appointment(0, 1, 100000, "", "Booked", d, "08:00-09:00"));
        assertThrows(ValidationException.class, () -> new Appointment(0, 1, 100000, "x", "Nope", d, "08:00-09:00"));
        assertThrows(ValidationException.class, () -> new Appointment(0, 1, 100000, "x", "Booked", null, "08:00-09:00"));
        assertThrows(ValidationException.class, () -> new Appointment(0, 1, 100000, "x", "Booked", d, "12:00-13:00"));
        assertThrows(ValidationException.class, () -> new Appointment(0, 1, 5, "x", "Booked", d, "08:00-09:00"));
    }
}
