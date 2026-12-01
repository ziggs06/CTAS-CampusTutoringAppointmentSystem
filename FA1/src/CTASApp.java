import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.InputMismatchException;
import java.util.Scanner;


//============================================================================================
/*
*                                      PLEASE NOTE:
* Running this program works fine in the integrated run terminal but the clearConsole() method
* For the best experience with for this program, compile and run in a terminal outside of
* IntelliJ or any  IDE
*
* Thanks,
*
* */
//============================================================================================
public class CTASApp {
    static Scanner input = new Scanner(System.in);

    static ArrayList<Student> students = new ArrayList<>();
    static ArrayList<Tutor> tutors = new ArrayList<>();
    static ArrayList<Appointment> appointments = new ArrayList<>();


    static String[] statusOptions = {"Booked", "Completed", "Cancelled", "Missed"};
    static String[] timeSlotOptions = {
            "08:00-09:00",
            "09:00-10:00",
            "10:00-11:00",
            "11:00-12:00",
            "13:00-14:00",
            "14:00-15:00"
    };


    public static void main(String[] args) {
        boolean programOver = false;

        while (!programOver) {
            clearConsole();

            System.out.println(" =========================================\n" +
                               " CAMPUS TUTORING APPOINTMENT SYSTEM (CTAS)\n" +
                               " =========================================");

            programOver = renderMainMenu();
        }
    }

    public static boolean renderMainMenu() {
        String[] menuOptions = {
                "1. Register Student",
                "2. Register Tutor",
                "3. Book Appointment",
                "4. Update Appointment Status",
                "5. View/Search Appointments",
                "6. View Reports",
                "7. Exit"
        };

        for (String option : menuOptions) {
            System.out.println(option);
        }
        try {
            System.out.println("Please choose an option(type in the number):");
            int selectedOption = input.nextInt();
            input.nextLine();

            switch (selectedOption) {
                case 1:
                    clearConsole();
                    if (addStudent()) {
                        System.out.println("Student Registered Successfully!");
                    }

                    pause();
                    return false;
                case 2:
                    clearConsole();
                    if (addTutor()){
                        System.out.println("Tutor Registered Successfully!");
                    }
                    pause();
                    return false;
                case 3:
                    clearConsole();
                    bookAppointment();
                    return false;
                case 4:
                    clearConsole();
                    updateAppointmentStatus();
                    pause();
                    return false;
                case 5:
                    clearConsole();
                    System.out.println("a) View all Appointments");
                    System.out.println("b) Search Appointments by Id");
                    System.out.println("Please choose an option(a/b):");

                    String option = input.nextLine().trim().toLowerCase();

                    switch (option) {
                        case "a":
                            clearConsole();
                            displayAllAppointments();
                            pause();
                            return false;

                        case "b":
                            clearConsole();
                            displayAllAppointments();
                            System.out.println("\n");
                            searchAppointmentsByParticipantId();
                            pause();
                            return false;

                        default:
                            System.out.println("Invalid option! Please enter a or b.");
                            pause();
                            return false;
                    }

                case 6:
                    clearConsole();
                    System.out.println("===== REPORTS =====\n");
                    System.out.println("1. Display All Appointments" +
                            "\n2. Display Appointment by Status" +
                            "\n3. Display All Students" +
                            "\n4. Display All Tutors" +
                            "\n5. Total Booked appointments" +
                            "\n6. Percentage of Completed Bookings");

                    int selectedReport = input.nextInt();
                    input.nextLine();
                    clearConsole();
                    switch (selectedReport) {
                        case 1:
                            displayAllAppointments();
                            pause();
                            return false;
                        case 2:
                            displayAppointmentsByStatus();
                            pause();
                            return false;
                        case 3:
                            displayStudents();
                            pause();
                            return false;
                        case 4:
                            displayTutors();
                            pause();
                            return false;
                        case 5:
                            int totalWithBookedStatus = countBookedAppointments();
                            System.out.println("Total Booked appointments: " + totalWithBookedStatus);
                            pause();
                            return false;
                        case 6:
                            double percentage = percentageCompletedAppointments();
                            System.out.printf("Completed appointments: %.1f%%%n", percentage);
                            pause();
                            return false;
                        default:
                            System.out.println("Invalid option! Please choose a number in the list!");
                            pause();
                            return false;
                    }
                case 7:
                    break;
                default:
                    System.out.println("Invalid option!");
                    pause();
                    return false;
            }

            return true;
        } catch (InputMismatchException e) {
            input.nextLine();
            System.out.println("Invalid input!");
            pause();
            return false;
        }

    }

    public static boolean addStudent() {
        int studentId = 0;
        String name = "";
        String programme = "";
        int yearOfStudy = 0;

        boolean valid = false;
        while (!valid) {
            try{
                System.out.println("Enter student number:");
                studentId = input.nextInt();
                input.nextLine();

                if (studentId < 100000 || studentId > 999999) {
                    throw new IllegalArgumentException("Student number must be between 100000 and 999999");
                }

                for  (Student student : students) {
                    if (studentId == student.getStudentNumber()) {
                        throw new IllegalArgumentException(
                                "Student number " + student.getStudentNumber() + " is already in use!"
                        );
                    }
                }

                valid = true;

            } catch (InputMismatchException e) {
                System.out.println("Please enter an integer");
                input.nextLine();
            } catch (IllegalArgumentException e) {
                System.out.println(e.getMessage());
            }
        }
        valid = false;
        while (!valid) {
            try{
                System.out.println("Enter student name:");
                name = input.nextLine().trim();

                if (name.isEmpty()){
                    throw new IllegalArgumentException("Student name is empty!");
                }

                valid = true;

            } catch (InputMismatchException e) {
                System.out.println("Please enter your name");
                input.nextLine();
            } catch (IllegalArgumentException e) {
                System.out.println(e.getMessage());
            }
        }
        valid = false;
        while (!valid) {
            try {
               System.out.println("Enter programme:");
               programme = input.nextLine().trim();

               if (programme.isEmpty()){
                   throw new IllegalArgumentException("Programme name is empty!");
               }

               valid = true;
            } catch (InputMismatchException e) {
                System.out.println("Please enter your programme");
                input.nextLine();
            } catch (IllegalArgumentException e) {
                System.out.println(e.getMessage());
            }
        }
        valid = false;
        while (!valid) {
            try {
                System.out.println("Enter year of study:");
                yearOfStudy = input.nextInt();
                input.nextLine();

                if (yearOfStudy < 1 || yearOfStudy > 4) {
                    throw new IllegalArgumentException("Year of study must be between 1 and 4");
                }

                valid = true;
            } catch (InputMismatchException e) {
                System.out.println("Please enter your year of study");
                input.nextLine();
            } catch (IllegalArgumentException e) {
                System.out.println(e.getMessage());
            }
        }

        Student newStudent = new Student(
                studentId,
                name,
                programme,
                yearOfStudy);
        students.add(newStudent);

        return true;
    }

    public static boolean addTutor() {
        int tutorNumber = 0;
        String name = "";
        String subjectArea = "";
        int maxAppointments = 0;

        boolean valid =false;
        while (!valid) {
            try {
                System.out.println("Enter tutor id:");
                tutorNumber = input.nextInt();
                input.nextLine();

                if (tutorNumber <= 0) {
                    throw  new IllegalArgumentException("Tutor id must be a positive integer");
                }

                for (Tutor tutor : tutors) {
                    if (tutorNumber == tutor.getId()) {
                        throw new IllegalArgumentException("Tutor id " + tutor.getId() + " is already in use!");
                    }
                }

                valid = true;
            } catch (InputMismatchException e) {
                System.out.println("Please enter your tutor id");
                input.nextLine();
            } catch (IllegalArgumentException e) {
                System.out.println(e.getMessage());
            }
        }

        valid = false;
        while (!valid) {
            try {
                System.out.println("Enter tutor name:");
                name = input.nextLine().trim();

                if (name.isEmpty()){
                    throw new IllegalArgumentException("Tutor name is empty!");
                }

                valid = true;

            } catch (InputMismatchException e) {
                System.out.println("Please enter your tutor name:");
                input.nextLine();
            } catch (IllegalArgumentException e) {
                System.out.println(e.getMessage());
            }
        }

        valid = false;
        while (!valid) {
            try{
                System.out.println("Enter Subject area:");
                subjectArea = input.nextLine().trim();

                if (subjectArea.isEmpty()){
                    throw new IllegalArgumentException("Subject area is empty!");
                }

                valid = true;
            } catch (InputMismatchException e) {
                System.out.println("Please enter your Subject area");
                input.nextLine();
            } catch (IllegalArgumentException e) {
                System.out.println(e.getMessage());
            }
        }

        valid = false;
        while (!valid) {
            try {
                System.out.println("Enter max appointment per day:");
                maxAppointments = input.nextInt();
                input.nextLine();

                if (maxAppointments <= 0) {
                    throw new IllegalArgumentException("Max appointment per day must be a positive integer");
                } else if (maxAppointments > 5){
                    throw new IllegalArgumentException("Can't have more than a 5 appointments per day!");
                }

                valid = true;

            } catch (InputMismatchException e) {
                System.out.println("Please enter your max appointment per day");
                input.nextLine();
            } catch (IllegalArgumentException e) {
                System.out.println(e.getMessage());
            }
        }

        Tutor newTutor = new Tutor(
                tutorNumber,
                name,
                subjectArea,
                maxAppointments
        );
        tutors.add(newTutor);

        return true;
    }

    public static void displayStudents() {
        System.out.println("===== REGISTERED STUDENTS =====");
        if (students.isEmpty()) {
            System.out.println("No students registered yet.");
            return;
        }
        int i = 0;
        for (Student student : students) {
            i ++;
            System.out.println((i) + ". " + student.getStudentNumber() + " | " + student.getName()
                    + " | " + student.getProgramme() + " | Year " + student.getYearOfStudy());
        }
    }

    public static void displayTutors() {
        System.out.println("===== REGISTERED TUTORS =====");
        if (tutors.isEmpty()) {
            System.out.println("No tutors registered yet.");
            return;
        }

        for (Tutor tutor : tutors) {
            System.out.println(tutor.toString());
        }
    }

    public static void displayAllAppointments() {
        System.out.println("===== ALL APPOINTMENTS =====");
        if (appointments.isEmpty()) {
            System.out.println("No appointments registered yet.");
        }

        for (Appointment appointment : appointments) {
            System.out.println(appointment.toString());
        }
    }

    public static void displayAppointmentsByStatus() {
        System.out.println("\n===== APPOINTMENTS =====");
        if (appointments.isEmpty()) {
            System.out.println("No appointments registered yet.");
            return;
        }

        boolean found = false;
        System.out.println("\n===== Booked =====");
        for (Appointment appointment : appointments) {

            int studentIndex = findStudentIndex(appointment.getStudentId());
            int tutorIndex = findTutorIndex(appointment.getTutorId());

            if (appointment.getStatus().equals("Booked")) {
                found = true;
                System.out.println("Appointment for          : " + students.get(studentIndex).getName() +"\n");
                System.out.println("Date/Time of Appointment : " + appointment.getDate() + " at " + appointment.getTime());

                System.out.println("Appointment ID           : " + appointment.getId());
                System.out.println("Tutor ID                 : " + appointment.getTutorId());
                System.out.println("Tutor Name               : " + tutors.get(tutorIndex).getName());
                System.out.println("Subject Expert in        : " + tutors.get(tutorIndex).getSubjectArea());

            }
        }

        if (!found) {
            System.out.println("No booked appointments yet.");
        }
        found = false;

        System.out.println("\n===== Completed =====");
        for (Appointment appointment : appointments) {

            int studentIndex = findStudentIndex(appointment.getStudentId());
            int tutorIndex = findTutorIndex(appointment.getTutorId());

            if (appointment.getStatus().equals("Completed")) {
                found = true;
                System.out.println("Appointment COMPLETED for: " + students.get(studentIndex).getName() +"\n");
                System.out.println("Date/Time of Appointment : " + appointment.getDate() + " at " + appointment.getTime());

                System.out.println("Appointment ID           : " + appointment.getId());
                System.out.println("Tutor ID                 : " + appointment.getTutorId());
                System.out.println("Tutor Name               : " + tutors.get(tutorIndex).getName());
                System.out.println("Subject Expert in        : " + tutors.get(tutorIndex).getSubjectArea());
            }
        }

        if (!found) {
            System.out.println("No appointments completed yet.");
        }
        found = false;

        System.out.println("\n===== Cancelled =====");
        for (Appointment appointment : appointments) {

            int studentIndex = findStudentIndex(appointment.getStudentId());
            int tutorIndex = findTutorIndex(appointment.getTutorId());

            if (appointment.getStatus().equals("Cancelled")) {
                found = true;
                System.out.println("Appointment CANCELLED for: " + students.get(studentIndex).getName() +"\n");
                System.out.println("Date/Time of Appointment : " + appointment.getDate() + " at " + appointment.getTime());

                System.out.println("Appointment ID           : " + appointment.getId());
                System.out.println("Tutor ID                 : " + appointment.getTutorId());
                System.out.println("Tutor Name               : " + tutors.get(tutorIndex).getName());
                System.out.println("Subject Expert in        : " + tutors.get(tutorIndex).getSubjectArea());
            }
        }

        if (!found) {
            System.out.println("No appointments cancelled yet.");
        }
        found = false;

        System.out.println("\n===== Missed =====");
        for (Appointment appointment : appointments) {

            int studentIndex = findStudentIndex(appointment.getStudentId());
            int tutorIndex = findTutorIndex(appointment.getTutorId());

            if (appointment.getStatus().equals("Missed")) {
                found = true;
                System.out.println("Appointment MISSED for: " + students.get(studentIndex).getName() +"\n");
                System.out.println("Date/Time of Appointment : " + appointment.getDate() + " at " + appointment.getTime());

                System.out.println("Appointment ID           : " + appointment.getId());
                System.out.println("Tutor ID                 : " + appointment.getTutorId());
                System.out.println("Tutor Name               : " + tutors.get(tutorIndex).getName());
                System.out.println("Subject Expert in        : " + tutors.get(tutorIndex).getSubjectArea());
            }
        }

        if (!found) {
            System.out.println("No appointments missed yet.");
        }
    }

    static int findStudentIndex(int studentId) {
        int studentIndex = -1;
        for (int position = 0; position < students.size(); position++) {
            if (students.get(position).getStudentNumber() == studentId) {
                studentIndex = position;
            }
        }

        return studentIndex;
    }

    static int findTutorIndex(int tutorId){
        int tutorIndex = -1;

        for (int position = 0; position < tutors.size(); position++) {
            if (tutors.get(position).getId() == tutorId) {
                tutorIndex = position;
            }
        }

        return tutorIndex;
    }

    private static void bookAppointment() {

        if (students.size() == 0 || tutors.size() == 0) {
            System.out.println("Register at least on student and tutor before booking.");
            pause();
            return;
        }

        int newAppointmentNumber = appointments.size()+1;
        Student student = readStudent();
        Tutor tutor = readTutor();
        String subjectText = readSubject();
        String dateText = readDate();
        String time = readTimeSlot();

        int studentAlreadyBooked = 0;
        for (Appointment appointment : appointments) {
            if (appointment.getStudentId() == student.getStudentNumber() &&
                appointment.getStatus().equals("Booked")) {
                studentAlreadyBooked++;
            }
        }

        if (studentAlreadyBooked >= 2) {
            System.out.println("Booking rejected, You already have 2 booked appointments!");
            pause();
            return;
        }


        for (Appointment appointment : appointments) {
            if (appointment.getStudentId() == student.getStudentNumber() &&
                    appointment.getDate().equals(dateText) &&
                    appointment.getTime().equals(time)
                    && appointment.getStatus().equals("Booked")
            ) {
                System.out.println("Booking rejected, You have already booked for this appointment at "
                        + dateText + " "+ time +"!");
                pause();
                return;
            }
        }

        int tutorCurrentlyScheduledBookings = 0;
        for (Appointment appointment : appointments) {
            if (appointment.getTutorId() == tutor.getId() &&
                    appointment.getDate().equals(dateText) &&
                    appointment.getStatus().equals("Booked")) {
                tutorCurrentlyScheduledBookings++;
            }
        }

        if (tutorCurrentlyScheduledBookings >= tutor.getMaxAppointmentsPerDay()) {
            System.out.println("Tutor has been booked fully for "+dateText+"!");
            pause();
            return;
        }

        for (Appointment appointment : appointments) {
            if (appointment.getTutorId() == tutor.getId() &&
                    appointment.getDate().equals(dateText) &&
                    appointment.getTime().equals(time) &&
                    appointment.getStatus().equals("Booked"))  {
                System.out.println("Booking rejected: " + tutor.getName() + " already has a booking on "
                        + dateText + " at " + time + "!");
                pause();
                return;
            }
        }

        Appointment newAppointment = new Appointment(
                newAppointmentNumber,
                tutor.getId(),
                student.getStudentNumber(),
                subjectText,
                "Booked",
                dateText,
                time);

        appointments.add(newAppointment);

        System.out.println("\nAppointment " + newAppointmentNumber + " booked successfully for "
                + student.getName() + " with " + tutor.getName() + "!");
        pause();


    }

    //returning an object
    private static Student readStudent() {
        while (true) {
            System.out.println("===== REGISTERED STUDENTS =====");
            for (Student student : students) {
                System.out.println(student.toString());
            }
            try {
                System.out.println("Enter student number:");
                int selected = input.nextInt();
                input.nextLine();

                for (Student student : students) {
                    if (student.getStudentNumber() == selected) {
                        System.out.println(student.getStudentNumber() + "->" + student.getName());
                        return student;
                    }
                }

                System.out.println("Student number not found! Register the student first.");
            } catch (InputMismatchException e) {
                input.nextLine();
                System.out.println("Please enter a valid student number");
            }
        }
    }

    private static Tutor readTutor() {
        while (true) {
            System.out.println("===== REGISTERED TUTORS =====");
            for (Tutor tutor : tutors) {
                System.out.println(tutor.toString());
            }


            try {
                System.out.println("Enter tutor ID:");
                int selected = input.nextInt();
                input.nextLine();

                for (Tutor tutor : tutors) {
                    if (tutor.getId() == selected) {
                        System.out.println(tutor.getId() + "->" + tutor.getName());
                        return tutor;
                    }
                }

                System.out.println("Tutor number not found! Register the tutor first.");
            } catch (InputMismatchException e) {
                input.nextLine();
                System.out.println("Please enter a valid tutor number");
            }
        }
    }

    private static String readSubject() {
        while (true) {
            System.out.println("What subject do you need tutoring in?");
            String text = input.nextLine().trim();

            if (text.isEmpty()) {
                System.out.println("Subject is empty!");
            } else {
                return text;
            }
        }
    }

    private static String readDate() {
        while(true) {
            System.out.println("Enter date (YYYY-MM-DD, eg. 2026-10-08):");
            String text = input.nextLine().trim();
            try {
                LocalDate date = LocalDate.parse(text);

                if (date.isBefore(LocalDate.now())) {
                    System.out.println("Date can't be in the past!");

                } else {
                    return date.toString();
                }

            } catch (DateTimeParseException e) {
                System.out.println("Invalid date format! Please use the correct format(YYYY-MM-DD)");
            }
        }
    }

    private static String readTimeSlot() {
        while (true) {
            System.out.println("What time slot do you need tutoring in?");
            for (int i = 0; i < timeSlotOptions.length; i++) {
                System.out.println((i+1) + ". " + timeSlotOptions[i]);
            }

            try {
                System.out.println("Choose a number from 1 to " + timeSlotOptions.length + ":");
                int selected = input.nextInt();
                input.nextLine();
                if (selected >= 1 && selected <= timeSlotOptions.length) {
                    return timeSlotOptions[selected-1];
                }

                System.out.println("Choice invalid. Choose a number from 1 to " + timeSlotOptions.length + ":");
            } catch (InputMismatchException e) {
                input.nextLine();
                System.out.println("Choice invalid. Please enter a number");
            }
        }
    }

    static void searchAppointmentsByParticipantId() {
        System.out.println("===== Search Appointments =====");

        boolean found = false;
        boolean giveUp = false;

        while (!found && !giveUp) {
            try {

                System.out.println("Enter appointment ID:");
                int searchTerm = input.nextInt();
                input.nextLine();

                for (Appointment appointment : appointments) {
                    if (appointment.getId() == searchTerm) {

                        int studentIndex = findStudentIndex(appointment.getStudentId());
                        int tutorIndex = findTutorIndex(appointment.getTutorId());

                        System.out.println("\n===== Appointment Details =====\n");
                        System.out.println("Appointment ID      : " + appointment.getId());
                        System.out.println("Appointment Status  : " + appointment.getStatus());
                        System.out.println("===============================");
                        System.out.println("Student Name        : " + students.get(studentIndex).getName());
                        System.out.println("Tutor Name          : " + tutors.get(tutorIndex).getName());
                        System.out.println("Subject             : " + appointment.getSubject());
                        System.out.println("Date of Appointment : " + appointment.getDate());
                        System.out.println("Time Slot           : " + appointment.getTime());
                        found = true;
                    }
                }

                if (!found) {
                    System.out.println("No such appointment found! Want to try again? (y/n)");
                    String choice = input.nextLine().trim();
                    if (!choice.equalsIgnoreCase("y")) {
                        giveUp = true;
                    }
                }

            } catch (InputMismatchException e) {
                input.nextLine();
                System.out.println("Please enter a valid search term");
            }
        }
    }

    static void updateAppointmentStatus() {
        System.out.println("===== Update Appointment Status =====");

        if (appointments.size() == 0) {
            System.out.println("No appointments to update yet.");
            return;
        }

        displayAllAppointments();
        System.out.println();

        int index = -1;
        boolean giveUp = false;

        while (index == -1 && !giveUp) {
            try {
                System.out.println("Enter appointment ID:");
                int searchTerm = input.nextInt();
                input.nextLine();

                for (Appointment appointment : appointments) {
                    if (appointment.getId() == searchTerm) {
                        index = appointments.indexOf(appointment);
                    }
                }

                if (index == -1) {
                    System.out.println("No such appointment found! Want to try again? (y/n)");
                    String choice = input.nextLine().trim();
                    if (!choice.equalsIgnoreCase("y")) {
                        giveUp = true;
                    }
                }

            } catch (InputMismatchException e) {
                input.nextLine();
                System.out.println("Please enter a valid appointment ID (a number)");
            }
        }

        if (giveUp) {
            return;
        }

        // Only Booked appointments can change; the others are final
        if (!appointments.get(index).getStatus().equals("Booked")) {
            System.out.println("Appointment " + appointments.get(index).getId() + " is already "
                    + appointments.get(index).getStatus() + " and can no longer be changed.");
            return;
        }

        String newStatus = null;

        while (newStatus == null) {
            System.out.println("Current status: " + appointments.get(index).getStatus());
            System.out.println("Enter new status (Completed, Cancelled or Missed):");
            String text = input.nextLine().trim();

            for (String option : statusOptions) {
                if (option.equalsIgnoreCase(text)) {
                    newStatus = option;
                }
            }

            if (newStatus == null) {
                System.out.println("Invalid status! Valid statuses are: Booked, Completed, Cancelled, Missed");
            } else if (newStatus.equals("Booked")) {
                System.out.println("The appointment is already Booked. Choose Completed, Cancelled or Missed.");
                newStatus = null;
            }
        }

        appointments.get(index).setStatus(newStatus);
        System.out.println("\nAppointment " + appointments.get(index).getId() + " is now marked as " + newStatus + ".");
    }

    static int countBookedAppointments() {
        int count = 0;
        for (Appointment appointment : appointments) {
            if (appointment.getStatus().equals("Booked")) {
                count++;
            }
        }

        return count;
    }

    static double percentageCompletedAppointments() {
        if (appointments.size() == 0) {
            return 0;
        }

        double percentageCompleted = 0;
        int count = 0;
        for (Appointment appointment : appointments) {
            if (appointment.getStatus().equals("Completed") ) {
                count++;
            }
        }

        if (count == 0) {
            return 0;
        }

        percentageCompleted = (count * 100.0 ) / appointments.size();

        return percentageCompleted;
    }

    public static void pause() {
        System.out.println("\nPress Enter to return to the menu...");
        input.nextLine();
        clearConsole();
    }

    public static void clearConsole() {
        try {
            String os = System.getProperty("os.name");
            if (os.contains("Windows")) {
                new ProcessBuilder("cmd", "/c", "cls").inheritIO().start().waitFor();
            } else {
                new ProcessBuilder("clear").inheritIO().start().waitFor();
            }
        } catch (Exception e) {
            // fallback if ProcessBuilder fails
            for (int i = 0; i < 50; i++) {
                System.out.println();
            }
        }
    }

}