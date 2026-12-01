public class Student {

    private int studentNumber;
    private String name;
    private String programme;
    private int yearOfStudy;

    public Student(int studentNumber, String  name, String programme, int yearOfStudy) {
        setStudentNumber(studentNumber);
        setName(name);
        setProgramme(programme);
        setYearOfStudy(yearOfStudy);
    }

    public int getStudentNumber() {
        return studentNumber;
    }

    public void setStudentNumber(int studentNumber) {
        if (studentNumber < 100000 || studentNumber > 999999) {
            throw new IllegalArgumentException("Invalid student number");
        }

        this.studentNumber = studentNumber;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Student name is empty!");
        }
        this.name = name.trim();
    }

    public String getProgramme() {
        return programme;
    }

    public void setProgramme(String programme) {
        if (programme == null || programme.trim().isEmpty()) {
            throw new IllegalArgumentException("Student programme is empty!");
        }
        this.programme = programme.trim();
    }

    public int getYearOfStudy() {
        return yearOfStudy;
    }

    public void setYearOfStudy(int yearOfStudy) {
        if (yearOfStudy < 1 || yearOfStudy > 4) {
            throw new IllegalArgumentException("Year of study must be between 1 and 4");
        }
        this.yearOfStudy = yearOfStudy;
    }

    @Override
    public String toString() {
        return studentNumber + " | " + name + " | " + programme + " | Year " + yearOfStudy;
    }
}
