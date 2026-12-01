package com.ctas.model;

import com.ctas.exception.ValidationException;

public class Tutor {

    private int id;
    private String name;
    private String subjectArea;
    private int maxAppointmentsPerDay;

    public Tutor(int id, String name, String subjectArea, int maxAppointmentsPerDay) {
        setId(id);
        setName(name);
        setSubjectArea(subjectArea);
        setMaxAppointmentsPerDay(maxAppointmentsPerDay);
    }

    public int getId() { return id; }

    public void setId(int id) {
        if (id < 1 || id > 999999) {
            throw new ValidationException("Tutor ID must be between 1 and 999999");
        }
        this.id = id;
    }

    public String getName() { return name; }

    public void setName(String name) {
        if (name == null || name.trim().isEmpty()) {
            throw new ValidationException("Tutor name is empty!");
        }
        this.name = name.trim();
    }

    public String getSubjectArea() { return subjectArea; }

    public void setSubjectArea(String subjectArea) {
        if (subjectArea == null || subjectArea.trim().isEmpty()) {
            throw new ValidationException("Subject area is empty!");
        }
        this.subjectArea = subjectArea.trim();
    }

    public int getMaxAppointmentsPerDay() { return maxAppointmentsPerDay; }

    public void setMaxAppointmentsPerDay(int maxAppointmentsPerDay) {
        if (maxAppointmentsPerDay < 1 || maxAppointmentsPerDay > 5) {
            throw new ValidationException("Max appointments per day must be between 1 and 5");
        }
        this.maxAppointmentsPerDay = maxAppointmentsPerDay;
    }

    @Override
    public String toString() {
        return id + " | " + name + " | " + subjectArea + " | Max sessions/day: " + maxAppointmentsPerDay;
    }
}
