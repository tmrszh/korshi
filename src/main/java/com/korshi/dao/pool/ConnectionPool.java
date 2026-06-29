package com.korshi.dao.pool;

import java.sql.Connection;

/** Abstraction over a JDBC connection pool, so DAOs/services depend on a mockable interface. */
public interface ConnectionPool {

    Connection getConnection();

    void shutdown();
}
