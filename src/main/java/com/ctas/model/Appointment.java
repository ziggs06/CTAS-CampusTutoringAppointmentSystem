package com.ctas.model;

import com.ctas.exception.ValidationException;

import java.time.LocalDate;
import java.util.List;

/**
 * A tutoring appointment. An id of 0 means "not saved yet": the database assigns the real id.
 * The "date can't be in the past" rule is NOT here, so that old Completed/Missed rows can be
 * loaded from the database; it is enforced when booking (see CtasService.book).
 */
public class Appointment {

    public static final List<String> STATUSES = List.of("Booked", "Completed", "Cancelled", "Missed");

    private int id;
    private int tutorId;
    private int studentId;
    private String subject;
    private String status;
    private LocalDate date;
    private String timeSlot;

    public Appointment(int id, int tutorId, int studentId, String subject,
                       String status, LocalDate date, String timeSlot) {
        setId(id);
        setTutorId(tutorId);
        setStudentId(studentId);
        setSubject(subject);
        setStatus(status);
        setDate(date);
        setTimeSlot(timeSlot);
    }

    /** Returns the canonical spelling of a status (case-insensitive) or throws. */
    public static String normalizeStatus(String status) {
        if (status == null || status.trim().isEmpty()) {
            throw new ValidationException("Status cannot be empty");
        }
        for (String option : STATUSES) {
            if (option.equalsIgnoreCase(status.trim())) {
                return option;
            }
        }
        throw new ValidationException("Status not recognized. Valid statuses: " + String.join(", ", STATUSES));
    }

    public int getId() { return id; }

    public void setId(int id) {
        if (id < 0) {
            throw new ValidationException("Appointment ID out of range");
        }
        this.id = id;
    }

    public int getTutorId() { return tutorId; }

    public void setTutorId(int tutorId) {
        if (tutorId < 1 || tutorId > 999999) {
            throw new ValidationException("Tutor ID out of range");
        }
        this.tutorId = tutorId;
    }

    public int getStudentId() { return studentId; }

    public void setStudentId(int studentId) {
        if (studentId < 100000 || studentId > 999999) {
            throw new ValidationException("Student number out of range");
        }
        this.studentId = studentId;
    }

    public String getSubject() { return subject; }

    public void setSubject(String subject) {
        if (subject == null || subject.trim().isEmpty()) {
            throw new ValidationException("Subject cannot be empty");
        }
        this.subject = subject.trim();
    }

    public String getStatus() { return status; }

    public void setStatus(String status) {
        this.status = normalizeStatus(status);
    }

    public boolean isBooked() { return "Booked".equals(status); }

    public LocalDate getDate() { return date; }

    public void setDate(LocalDate date) {
        if (date == null) {
            throw new ValidationException("Choose a date");
        }
        this.date = date;
    }

    public String getTimeSlot() { return timeSlot; }

    public void setTimeSlot(String timeSlot) {
        if (!TimeSlots.isValid(timeSlot)) {
            throw new ValidationException("Choose a time slot");
        }
        this.timeSlot = timeSlot;
    }

    @Override
    public String toString() {
        return "ID " + id + " | " + date + " | " + timeSlot + " | Tutor: " + tutorId
                + " | Student: " + studentId + " | " + subject + " | " + status;
    }
}
