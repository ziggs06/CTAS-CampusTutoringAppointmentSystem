public class ClassTest {
    public static void main(String[] args) {

        Student s = new Student(517562, "Ivan Zigirumugabe",
                "BIT", 2);

        Tutor t = new Tutor(1001, "Alice", "Java", 3);

        Appointment a = new Appointment(1, 309788, 566799,
                "Mathematics", "Booked", "2026-10-03",
                "08:00-09:00");
        System.out.println("==== Objects ====");
        System.out.println(s);
        System.out.println(t);
        System.out.println(a);

        //Should be rejected
        try {
            String status = "Pending";
            System.out.println("\nAttempting to change status to PENDING.....");

            a.setStatus("Pending");
            System.out.println("\nStatus update for appointment" + a.getTutorId() + ": "
                    + a.getStatus());

        } catch (IllegalArgumentException e) {
            System.out.println("Rejected: " + e.getMessage());
        }

        try {
            String oldDate = "2020-01-01";
            System.out.println("Attempting to set to an old date "+ oldDate +".....");
            a.setDate(oldDate);
        } catch (IllegalArgumentException e) {
            System.out.println("Rejected: " + e.getMessage());
        }
    }
}
