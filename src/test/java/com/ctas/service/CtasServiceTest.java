package com.ctas.service;

import com.ctas.dao.AppointmentDao;
import com.ctas.db.Database;
import com.ctas.exception.DataAccessException;
import com.ctas.exception.ValidationException;
import com.ctas.model.Appointment;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class CtasServiceTest {

    private static final LocalDate DAY = LocalDate.now().plusDays(3);
    private static final String S1 = "08:00-09:00", S2 = "09:00-10:00", S3 = "10:00-11:00";

    private Database db;
    private CtasService service;

    @BeforeEach
    void setUp(@TempDir Path tmp) {
        db = new Database(tmp.resolve("test.db"));
        service = new CtasService(db);
        service.registerStudent(100001, "Ann", "BSc", 1);
        service.registerStudent(100002, "Ben", "BSc", 2);
        service.registerStudent(100003, "Cleo", "BSc", 3);
        service.registerTutor(1, "Tutor One", "Math", 3);
        service.registerTutor(2, "Tutor Two", "Physics", 1);
    }

    private ValidationException rejected(Runnable action) {
        return assertThrows(ValidationException.class, action::run);
    }

    @Test
    void duplicateStudentAndTutorRejected() {
        assertTrue(rejected(() -> service.registerStudent(100001, "Other", "BSc", 1)).getMessage().contains("already in use"));
        assertTrue(rejected(() -> service.registerTutor(1, "Other", "Math", 2)).getMessage().contains("already in use"));
        assertEquals(3, service.listStudents().size());
    }

    @Test
    void invalidInputNeverReachesTheDatabase() {
        rejected(() -> service.registerStudent(5, "Ann", "BSc", 1));
        rejected(() -> service.registerTutor(1000000, "T", "Math", 2));
    }

    @Test
    void bookingAssignsDatabaseIdAndShowsInViews() {
        Appointment a = service.book(1, 100001, "Calculus", DAY, S1);
        assertTrue(a.getId() > 0);
        assertEquals("Booked", a.getStatus());
        var views = service.listAppointments();
        assertEquals(1, views.size());
        assertEquals("Ann", views.get(0).studentName());
        assertEquals("Tutor One", views.get(0).tutorName());
        assertEquals(DAY, views.get(0).date());
    }

    @Test
    void pastDatesAndUnknownPeopleRejected() {
        rejected(() -> service.book(1, 100001, "x", LocalDate.now().minusDays(1), S1));
        rejected(() -> service.book(1, 999999, "x", DAY, S1));
        rejected(() -> service.book(99, 100001, "x", DAY, S1));
        assertTrue(service.listAppointments().isEmpty());
    }

    @Test
    void tutorCannotBeDoubleBooked_butCancelledSlotCanBeRebooked() {
        Appointment first = service.book(1, 100001, "x", DAY, S1);
        assertTrue(rejected(() -> service.book(1, 100002, "y", DAY, S1)).getMessage().contains("already has a booking"));

        service.updateAppointmentStatus(first.getId(), "Cancelled");
        assertDoesNotThrow(() -> service.book(1, 100002, "y", DAY, S1));
    }

    @Test
    void studentCannotBeInTwoPlacesAtOnce() {
        service.book(1, 100001, "x", DAY, S1);
        assertTrue(rejected(() -> service.book(2, 100001, "y", DAY, S1)).getMessage().contains("already has a booking"));
    }

    @Test
    void studentLimitedToTwoBookedAppointments() {
        service.book(1, 100001, "a", DAY, S1);
        service.book(1, 100001, "b", DAY, S2);
        assertTrue(rejected(() -> service.book(1, 100001, "c", DAY, S3)).getMessage().contains("2 booked"));
    }

    @Test
    void tutorDailyLimitEnforced() {
        service.book(2, 100001, "a", DAY, S1);   // tutor 2 allows only 1 per day
        assertTrue(rejected(() -> service.book(2, 100002, "b", DAY, S2)).getMessage().contains("fully booked"));
        assertDoesNotThrow(() -> service.book(2, 100002, "b", DAY.plusDays(1), S2));
    }

    @Test
    void onlyBookedAppointmentsCanChange() {
        Appointment a = service.book(1, 100001, "x", DAY, S1);
        rejected(() -> service.updateAppointmentStatus(a.getId(), "Booked"));
        rejected(() -> service.updateAppointmentStatus(a.getId(), "Nonsense"));
        service.updateAppointmentStatus(a.getId(), "completed");
        assertTrue(rejected(() -> service.updateAppointmentStatus(a.getId(), "Cancelled")).getMessage().contains("no longer be changed"));
        rejected(() -> service.updateAppointmentStatus(12345, "Completed"));
    }

    @Test
    void reportCountsAndPercentage() {
        assertEquals(0, service.report().completedPercent());
        Appointment a = service.book(1, 100001, "a", DAY, S1);
        Appointment b = service.book(1, 100002, "b", DAY, S2);
        service.book(1, 100003, "c", DAY, S3);
        service.updateAppointmentStatus(a.getId(), "Completed");
        service.updateAppointmentStatus(b.getId(), "Missed");
        Report r = service.report();
        assertEquals(1, r.booked());
        assertEquals(1, r.completed());
        assertEquals(1, r.missed());
        assertEquals(3, r.total());
        assertEquals(100.0 / 3, r.completedPercent(), 0.001);
    }

    // ---- the database itself is a second line of defence behind the service checks ----

    @Test
    void uniqueIndexBlocksDoubleBookingEvenIfServiceChecksAreBypassed() {
        service.book(1, 100001, "x", DAY, S1);
        AppointmentDao dao = new AppointmentDao();
        Appointment sneaky = new Appointment(0, 1, 100002, "y", "Booked", DAY, S1);
        DataAccessException e = assertThrows(DataAccessException.class,
                () -> db.inTransaction(c -> dao.insert(c, sneaky)));
        assertEquals("That tutor is already booked at that date and time.", e.getMessage());
        assertNotNull(e.getCause());
    }

    @Test
    void foreignKeysAreEnforced() {
        AppointmentDao dao = new AppointmentDao();
        Appointment orphan = new Appointment(0, 1, 777777, "x", "Booked", DAY, S1);
        DataAccessException e = assertThrows(DataAccessException.class,
                () -> db.inTransaction(c -> dao.insert(c, orphan)));
        assertTrue(e.getMessage().contains("does not exist"));
    }

    @Test
    void failedTransactionRollsBack() {
        AppointmentDao dao = new AppointmentDao();
        assertThrows(RuntimeException.class, () -> db.inTransaction(c -> {
            dao.insert(c, new Appointment(0, 1, 100001, "x", "Booked", DAY, S1));
            throw new ValidationException("boom");
        }));
        assertTrue(service.listAppointments().isEmpty());
    }

    @Test
    void dataSurvivesReopeningTheDatabase(@TempDir Path other) {
        Path file = other.resolve("persist.db");
        new CtasService(new Database(file)).registerStudent(100009, "Zed", "BSc", 4);
        assertEquals(1, new CtasService(new Database(file)).listStudents().size());
    }

    @Test
    void sampleDataLoadsOnceAndIsSafeToRepeat() {
        int first = SampleData.load(service);
        assertTrue(first > 0);
        int before = service.listAppointments().size();
        SampleData.load(service);
        assertEquals(before, service.listAppointments().size());
    }
}
