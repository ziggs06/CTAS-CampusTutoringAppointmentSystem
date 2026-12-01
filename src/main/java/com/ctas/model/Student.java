package com.ctas.model;

import com.ctas.exception.ValidationException;

public class Student {

    private int studentNumber;
    private String name;
    private String programme;
    private int yearOfStudy;

    public Student(int studentNumber, String name, String programme, int yearOfStudy) {
        setStudentNumber(studentNumber);
        setName(name);
        setProgramme(programme);
        setYearOfStudy(yearOfStudy);
    }

    public int getStudentNumber() { return studentNumber; }

    public void setStudentNumber(int studentNumber) {
        if (studentNumber < 100000 || studentNumber > 999999) {
            throw new ValidationException("Student number must be between 100000 and 999999");
        }
        this.studentNumber = studentNumber;
    }

    public String getName() { return name; }

    public void setName(String name) {
        if (name == null || name.trim().isEmpty()) {
            throw new ValidationException("Student name is empty!");
        }
        this.name = name.trim();
    }

    public String getProgramme() { return programme; }

    public void setProgramme(String programme) {
        if (programme == null || programme.trim().isEmpty()) {
            throw new ValidationException("Programme is empty!");
        }
        this.programme = programme.trim();
    }

    public int getYearOfStudy() { return yearOfStudy; }

    public void setYearOfStudy(int yearOfStudy) {
        if (yearOfStudy < 1 || yearOfStudy > 4) {
            throw new ValidationException("Year of study must be between 1 and 4");
        }
        this.yearOfStudy = yearOfStudy;
    }

    @Override
    public String toString() {
        return studentNumber + " | " + name + " | " + programme + " | Year " + yearOfStudy;
    }
}
