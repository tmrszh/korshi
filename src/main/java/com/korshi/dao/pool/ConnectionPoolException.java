package com.korshi.dao.pool;

/**
 * Thrown when the custom connection pool cannot supply or initialize a connection.
 */
public class ConnectionPoolException extends RuntimeException {

    public ConnectionPoolException(String message, Throwable cause) {
        super(message, cause);
    }

    public ConnectionPoolException(String message) {
        super(message);
    }
}
