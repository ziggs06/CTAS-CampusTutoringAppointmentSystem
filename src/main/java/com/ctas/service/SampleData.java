package com.ctas.service;

import com.ctas.exception.CtasException;
import com.ctas.model.Appointment;

import java.time.LocalDate;
import java.util.function.Supplier;

/** Demo data for first-time users and screenshots. Goes through the service, so every rule still applies. */
public final class SampleData {

    private SampleData() { }

    /** @return how many records were added; 0 if the demo data is already there */
    public static int load(CtasService s) {
        int added = 0;
        LocalDate d = LocalDate.now();

        added += count(attempt(() -> s.registerStudent(202301, "Amara Nkosi", "BSc Computer Science", 2)));
        added += count(attempt(() -> s.registerStudent(202302, "Liam van der Merwe", "BCom Accounting", 1)));
        added += count(attempt(() -> s.registerStudent(202303, "Zanele Dlamini", "BEng Electrical", 3)));
        added += count(attempt(() -> s.registerStudent(202304, "Noah Petersen", "BSc Mathematics", 4)));
        added += count(attempt(() -> s.registerStudent(202305, "Aisha Khan", "BSc Physics", 2)));

        added += count(attempt(() -> s.registerTutor(1, "Dr. Naledi Mokoena", "Mathematics", 3)));
        added += count(attempt(() -> s.registerTutor(2, "Thabo Jacobs", "Programming", 2)));
        added += count(attempt(() -> s.registerTutor(3, "Priya Naidoo", "Accounting", 4)));

        if (added < 8) {
            return added;   // demo people already exist: loading again would only pile up duplicate bookings
        }

        Appointment a1 = attempt(() -> s.book(1, 202301, "Calculus II", d.plusDays(1), "09:00-10:00"));
        Appointment a2 = attempt(() -> s.book(2, 202301, "Java collections", d.plusDays(2), "10:00-11:00"));
        Appointment a3 = attempt(() -> s.book(3, 202302, "Financial statements", d.plusDays(1), "13:00-14:00"));
        Appointment a4 = attempt(() -> s.book(1, 202303, "Linear algebra", d.plusDays(3), "08:00-09:00"));
        Appointment a5 = attempt(() -> s.book(2, 202304, "Data structures", d.plusDays(1), "11:00-12:00"));
        Appointment a6 = attempt(() -> s.book(1, 202305, "Differential equations", d.plusDays(4), "14:00-15:00"));
        Appointment a7 = attempt(() -> s.book(3, 202304, "Cost accounting", d.plusDays(5), "09:00-10:00"));
        for (Appointment a : new Appointment[]{a1, a2, a3, a4, a5, a6, a7}) {
            added += count(a);
        }

        // only touch appointments created just now, never existing user data
        setStatus(s, a1, "Completed");
        setStatus(s, a3, "Completed");
        setStatus(s, a5, "Cancelled");
        setStatus(s, a6, "Missed");
        return added;
    }

    private static void setStatus(CtasService s, Appointment a, String status) {
        if (a != null) {
            attempt(() -> { s.updateAppointmentStatus(a.getId(), status); return status; });
        }
    }

    private static int count(Object created) {
        return created == null ? 0 : 1;
    }

    private static <T> T attempt(Supplier<T> action) {
        try {
            return action.get();
        } catch (CtasException e) {
            return null;   // already there, or a rule said no: fine for demo data
        }
    }
}
