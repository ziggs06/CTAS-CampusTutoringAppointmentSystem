package com.ctas.db;

import com.ctas.exception.DataAccessException;
import org.sqlite.SQLiteErrorCode;
import org.sqlite.SQLiteException;

import java.sql.SQLException;

/** Turns low-level SQLExceptions into DataAccessExceptions with user-friendly messages. */
final class SqlErrors {

    private SqlErrors() { }

    static DataAccessException translate(SQLException e) {
        String msg = e.getMessage() == null ? "" : e.getMessage();

        if (e instanceof SQLiteException se) {
            SQLiteErrorCode code = se.getResultCode();
            if (code == SQLiteErrorCode.SQLITE_CONSTRAINT_PRIMARYKEY
                    || code == SQLiteErrorCode.SQLITE_CONSTRAINT_UNIQUE) {
                return new DataAccessException(duplicateMessage(msg), e);
            }
            if (code == SQLiteErrorCode.SQLITE_CONSTRAINT_FOREIGNKEY) {
                return new DataAccessException("That student or tutor does not exist (or is still in use).", e);
            }
            if (code == SQLiteErrorCode.SQLITE_CONSTRAINT_CHECK
                    || code == SQLiteErrorCode.SQLITE_CONSTRAINT_NOTNULL) {
                return new DataAccessException("A value was rejected by a database rule.", e);
            }
            if (code == SQLiteErrorCode.SQLITE_BUSY || code == SQLiteErrorCode.SQLITE_LOCKED) {
                return new DataAccessException("The database is busy. Please try again.", e);
            }
        }
        return new DataAccessException("A database error occurred.", e);
    }

    private static String duplicateMessage(String msg) {
        if (msg.contains("appointment.tutor_id"))   return "That tutor is already booked at that date and time.";
        if (msg.contains("appointment.student_id")) return "That student already has a booking at that date and time.";
        if (msg.contains("student.student_number")) return "That student number is already in use.";
        if (msg.contains("tutor.id"))               return "That tutor ID is already in use.";
        return "That record already exists.";
    }
}
