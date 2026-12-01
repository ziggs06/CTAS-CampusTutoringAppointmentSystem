package com.ctas.exception;

/** Base type for every error the UI is expected to catch and show to the user. */
public abstract class CtasException extends RuntimeException {
    protected CtasException(String message) { super(message); }
    protected CtasException(String message, Throwable cause) { super(message, cause); }
}
