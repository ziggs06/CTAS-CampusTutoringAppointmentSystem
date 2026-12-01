package com.ctas.model;

import java.time.LocalDate;

/** Read-only row for display: an appointment joined with student and tutor names. */
public record AppointmentView(int id, LocalDate date, String timeSlot,
                              int studentNumber, String studentName,
                              int tutorId, String tutorName,
                              String subject, String status) { }
