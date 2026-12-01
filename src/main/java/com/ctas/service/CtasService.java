package com.ctas.service;

import com.ctas.dao.AppointmentDao;
import com.ctas.dao.StudentDao;
import com.ctas.dao.TutorDao;
import com.ctas.db.Database;
import com.ctas.exception.ValidationException;
import com.ctas.model.Appointment;
import com.ctas.model.AppointmentView;
import com.ctas.model.Student;
import com.ctas.model.Tutor;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

/**
 * The business layer. The UI only talks to this class.
 * Models validate their own fields; this class enforces the rules that involve other rows,
 * and runs each operation in one transaction so the check and the write can't be split apart.
 */
public class CtasService {

    public static final int MAX_BOOKED_PER_STUDENT = 2;

    private final Database db;
    private final StudentDao students = new StudentDao();
    private final TutorDao tutors = new TutorDao();
    private final AppointmentDao appointments = new AppointmentDao();

    public CtasService(Database db) {
        this.db = db;
    }

    // ---------- registration ----------

    public Student registerStudent(int studentNumber, String name, String programme, int yearOfStudy) {
        Student student = new Student(studentNumber, name, programme, yearOfStudy);   // validates
        db.inTransaction(c -> {
            if (students.findById(c, studentNumber).isPresent()) {
                throw new ValidationException("Student number " + studentNumber + " is already in use!");
            }
            students.insert(c, student);
        });
        return student;
    }

    public Tutor registerTutor(int id, String name, String subjectArea, int maxAppointmentsPerDay) {
        Tutor tutor = new Tutor(id, name, subjectArea, maxAppointmentsPerDay);        // validates
        db.inTransaction(c -> {
            if (tutors.findById(c, id).isPresent()) {
                throw new ValidationException("Tutor ID " + id + " is already in use!");
            }
            tutors.insert(c, tutor);
        });
        return tutor;
    }

    // ---------- booking ----------

    public Appointment book(int tutorId, int studentId, String subject, LocalDate date, String timeSlot) {
        Appointment appointment = new Appointment(0, tutorId, studentId, subject, "Booked", date, timeSlot);
        if (date.isBefore(LocalDate.now())) {
            throw new ValidationException("Date can't be in the past!");
        }

        return db.transaction(c -> {
            Student student = students.findById(c, studentId).orElseThrow(() ->
                    new ValidationException("Student " + studentId + " not found. Register the student first."));
            Tutor tutor = tutors.findById(c, tutorId).orElseThrow(() ->
                    new ValidationException("Tutor " + tutorId + " not found. Register the tutor first."));

            if (appointments.countBookedForStudent(c, studentId) >= MAX_BOOKED_PER_STUDENT) {
                throw new ValidationException("Booking rejected: " + student.getName() + " already has "
                        + MAX_BOOKED_PER_STUDENT + " booked appointments!");
            }
            if (appointments.studentHasBookingAt(c, studentId, date, timeSlot)) {
                throw new ValidationException("Booking rejected: " + student.getName()
                        + " already has a booking on " + date + " at " + timeSlot + "!");
            }
            if (appointments.countBookedForTutorOnDate(c, tutorId, date) >= tutor.getMaxAppointmentsPerDay()) {
                throw new ValidationException(tutor.getName() + " is fully booked on " + date + "!");
            }
            if (appointments.tutorHasBookingAt(c, tutorId, date, timeSlot)) {
                throw new ValidationException("Booking rejected: " + tutor.getName()
                        + " already has a booking on " + date + " at " + timeSlot + "!");
            }

            appointments.insert(c, appointment);   // unique indexes are the safety net behind the checks above
            return appointment;
        });
    }

    /** Only a Booked appointment can change; Completed, Cancelled and Missed are final. */
    public void updateAppointmentStatus(int appointmentId, String newStatus) {
        String status = Appointment.normalizeStatus(newStatus);
        db.inTransaction(c -> {
            Appointment a = appointments.findById(c, appointmentId).orElseThrow(() ->
                    new ValidationException("No appointment with ID " + appointmentId));
            if (!a.isBooked()) {
                throw new ValidationException("Appointment " + a.getId() + " is already " + a.getStatus()
                        + " and can no longer be changed.");
            }
            if ("Booked".equals(status)) {
                throw new ValidationException("The appointment is already Booked. Choose Completed, Cancelled or Missed.");
            }
            appointments.updateStatus(c, appointmentId, status);
        });
    }

    // ---------- queries ----------

    public List<Student> listStudents() {
        return db.read(students::findAll);
    }

    public List<Tutor> listTutors() {
        return db.read(tutors::findAll);
    }

    public List<AppointmentView> listAppointments() {
        return db.read(appointments::findAllViews);
    }

    public Report report() {
        Map<String, Integer> counts = db.read(appointments::countByStatus);
        return new Report(counts.getOrDefault("Booked", 0), counts.getOrDefault("Completed", 0),
                counts.getOrDefault("Cancelled", 0), counts.getOrDefault("Missed", 0));
    }
}
