package com.example.hw3.exception;

import java.sql.SQLException;

/** Wraps a {@link SQLException} so callers are not forced to handle a checked exception. */
public class DatabaseException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public DatabaseException(String message, SQLException cause) {
        super(message, cause);
    }
}
