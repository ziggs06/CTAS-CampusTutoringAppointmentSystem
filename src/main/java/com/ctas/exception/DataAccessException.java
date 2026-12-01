package com.ctas.exception;

/** Wraps SQLException so no JDBC type leaks above the db/DAO layer. Keeps the cause for logging. */
public class DataAccessException extends CtasException {
    public DataAccessException(String message, Throwable cause) { super(message, cause); }
}
