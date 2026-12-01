package com.ctas.model;

import java.util.List;

/** The bookable time slots. Must match the CHECK constraint in schema.sql. */
public final class TimeSlots {
    public static final List<String> ALL = List.of(
            "08:00-09:00", "09:00-10:00", "10:00-11:00",
            "11:00-12:00", "13:00-14:00", "14:00-15:00");

    private TimeSlots() { }

    public static boolean isValid(String slot) {
        return slot != null && ALL.contains(slot);
    }
}
