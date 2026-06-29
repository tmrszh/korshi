package com.korshi.dao.pool;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Hand-written thread-safe JDBC connection pool. No ORM or third-party
 * pooling library is used, per the project's data-access requirements.
 *
 * <p>Connections are created eagerly up to {@code minSize} and lazily up to
 * {@code maxSize}. Borrowed connections are wrapped in a {@link PooledConnection}
 * proxy so that callers can use the standard try-with-resources idiom; calling
 * {@code close()} on the proxy returns the real connection to the pool.</p>
 */
public class CustomConnectionPool implements ConnectionPool {

    private static final Logger log = LoggerFactory.getLogger(CustomConnectionPool.class);

    private final String url;
    private final String user;
    private final String password;
    private final int maxSize;
    private final long connectionTimeoutMs;

    private final BlockingQueue<Connection> availableConnections;
    private final AtomicInteger createdCount = new AtomicInteger(0);

    public CustomConnectionPool(String driver, String url, String user, String password,
                                 int minSize, int maxSize, long connectionTimeoutMs) {
        this.url = url;
        this.user = user;
        this.password = password;
        this.maxSize = maxSize;
        this.connectionTimeoutMs = connectionTimeoutMs;
        this.availableConnections = new LinkedBlockingQueue<>(maxSize);

        try {
            Class.forName(driver);
        } catch (ClassNotFoundException e) {
            throw new ConnectionPoolException("JDBC driver not found: " + driver, e);
        }

        for (int i = 0; i < minSize; i++) {
            availableConnections.offer(createRealConnection());
        }
        log.info("Connection pool initialized with {} connections (max {})", minSize, maxSize);
    }

    /**
     * Borrows a connection from the pool, creating a new one if the pool has
     * not yet reached {@code maxSize}, or waiting up to the configured
     * timeout otherwise.
     *
     * @return a proxied {@link Connection} whose {@code close()} returns it to the pool
     * @throws ConnectionPoolException if no connection becomes available in time
     */
    public Connection getConnection() {
        try {
            Connection real = availableConnections.poll();
            if (real == null && createdCount.get() < maxSize) {
                real = createRealConnection();
            }
            if (real == null) {
                real = availableConnections.poll(connectionTimeoutMs, TimeUnit.MILLISECONDS);
            }
            if (real == null) {
                throw new ConnectionPoolException("Timed out waiting for a free connection");
            }
            return PooledConnection.wrap(real, this);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new ConnectionPoolException("Interrupted while waiting for a connection", e);
        }
    }

    void releaseConnection(Connection real) {
        if (!availableConnections.offer(real)) {
            closeQuietly(real);
        }
    }

    public synchronized void shutdown() {
        availableConnections.forEach(this::closeQuietly);
        availableConnections.clear();
        log.info("Connection pool shut down");
    }

    private Connection createRealConnection() {
        try {
            Properties props = new Properties();
            props.setProperty("user", user);
            props.setProperty("password", password);
            Connection connection = DriverManager.getConnection(url, props);
            createdCount.incrementAndGet();
            return connection;
        } catch (SQLException e) {
            throw new ConnectionPoolException("Failed to create a new database connection", e);
        }
    }

    private void closeQuietly(Connection connection) {
        try {
            connection.close();
        } catch (SQLException e) {
            log.warn("Failed to close pooled connection", e);
        }
    }
}
