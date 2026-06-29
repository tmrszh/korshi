package com.korshi.dao.pool;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.sql.Connection;

/**
 * Dynamic proxy wrapping a real JDBC {@link Connection} so that calling
 * {@code close()} returns the connection back to the owning pool instead of
 * physically closing it.
 */
final class PooledConnection implements InvocationHandler {

    private final Connection realConnection;
    private final CustomConnectionPool pool;
    private volatile boolean closed = false;

    private PooledConnection(Connection realConnection, CustomConnectionPool pool) {
        this.realConnection = realConnection;
        this.pool = pool;
    }

    static Connection wrap(Connection realConnection, CustomConnectionPool pool) {
        return (Connection) Proxy.newProxyInstance(
                Connection.class.getClassLoader(),
                new Class[]{Connection.class},
                new PooledConnection(realConnection, pool));
    }

    @Override
    public Object invoke(Object proxy, Method method, Object[] args) throws Throwable {
        switch (method.getName()) {
            case "close":
                if (!closed) {
                    closed = true;
                    if (!realConnection.getAutoCommit()) {
                        realConnection.setAutoCommit(true);
                    }
                    pool.releaseConnection(realConnection);
                }
                return null;
            case "isClosed":
                return closed;
            default:
                if (closed) {
                    throw new IllegalStateException("Connection has already been returned to the pool");
                }
                return method.invoke(realConnection, args);
        }
    }
}
