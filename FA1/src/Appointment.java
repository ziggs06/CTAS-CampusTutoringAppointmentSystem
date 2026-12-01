import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Arrays;

public class Appointment {

    private int id;
    private int tutorId;
    private int studentId;
    private String subject;
    private String status;
    private String date;
    private String time;

    public Appointment(int id, int tutorId,
                       int studentId, String subject,
                       String status, String date,
                       String time) {
        setId(id);
        setTutorId(tutorId);
        setStudentId(studentId);
        setSubject(subject);
        setStatus(status);
        setDate(date);
        setTime(time);
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        if (id < 0 || id > 999999) {
            throw new IllegalArgumentException("Appointment Id out of range");
        }

        this.id = id;
    }

    public int getTutorId() {
        return tutorId;
    }

    public void setTutorId(int tutorId) {
        if (tutorId < 0 || tutorId > 999999) {
            throw new IllegalArgumentException("Tutor Id out of range");
        }

        this.tutorId = tutorId;
    }

    public int getStudentId() {
        return studentId;
    }

    public void setStudentId(int studentId) {
        if (studentId < 0 || studentId > 999999) {
            throw new IllegalArgumentException("Student Id out of range");
        }

        this.studentId = studentId;
    }

    public String getSubject() {
        return subject;
    }

    public void setSubject(String subject) {
        if (subject == null || subject.equals("")) {
            throw new IllegalArgumentException("Subject cannot be empty");
        }

        this.subject = subject;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        if (status == null || status.trim().isEmpty()) {
            throw new IllegalArgumentException("Status cannot be empty");
        }

        String[] validStatuses = {"Booked", "Completed", "Cancelled", "Missed"};
        for (String option : validStatuses) {
            if (option.equalsIgnoreCase(status.trim())) {
                this.status = option;
                return;
            }
        }
        throw new IllegalArgumentException("Status not recognized\n" +
                "Valid statuses: " + Arrays.toString(validStatuses) +"\n");
    }

    public String getDate() {
        return date;
    }

    public void setDate(String date) {

        try {
            LocalDate formattedDate = LocalDate.parse(date);
            if (formattedDate.isBefore(LocalDate.now())) {
                throw new IllegalArgumentException("Date can't be in the past!");
            } else {
                this.date = date;
            }
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException("Invalid date format! Use yyyy-mm-dd, e.g. 2026-10-05");
        }
    }

    public String getTime() {
        return time;
    }

    public void setTime(String time) {
        if (time == null || time.equals("")) {
            throw new IllegalArgumentException("Time cannot be empty: Choose a time slot!");
        }

        this.time = time;
    }

    @Override
    public String toString() {
        return "ID " + id + " | " + date + " | " + time + " | Tutor: " + tutorId
                + " | Student: " + studentId + " | " + subject + " | " + status;    }
}
