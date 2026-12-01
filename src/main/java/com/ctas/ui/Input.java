package com.ctas.ui;

import com.ctas.exception.ValidationException;

/** Small helpers for reading form fields; failures become ValidationExceptions the guard() shows. */
final class Input {

    private Input() { }

    static int wholeNumber(String text, String fieldName) {
        try {
            return Integer.parseInt(text == null ? "" : text.trim());
        } catch (NumberFormatException e) {
            throw new ValidationException(fieldName + " must be a whole number");
        }
    }

    static <T> T required(T value, String message) {
        if (value == null) {
            throw new ValidationException(message);
        }
        return value;
    }
}
