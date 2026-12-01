package com.ctas.exception;

/** Bad input or a broken business rule. The message is safe to show to the user. */
public class ValidationException extends CtasException {
    public ValidationException(String message) { super(message); }
}
