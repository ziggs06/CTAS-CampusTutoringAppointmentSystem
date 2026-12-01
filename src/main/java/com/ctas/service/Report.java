package com.ctas.service;

/** Appointment counts per status. */
public record Report(int booked, int completed, int cancelled, int missed) {

    public int total() {
        return booked + completed + cancelled + missed;
    }

    /** Completed appointments as a percentage of all appointments (0 when there are none). */
    public double completedPercent() {
        return total() == 0 ? 0 : completed * 100.0 / total();
    }
}
