package com.korshi.exception;

/**
 * Wraps low-level {@link java.sql.SQLException}s so that callers above the
 * DAO layer do not need to deal with checked SQL exceptions directly.
 */
public class DaoException extends RuntimeException {

    public DaoException(String message, Throwable cause) {
        super(message, cause);
    }
}
