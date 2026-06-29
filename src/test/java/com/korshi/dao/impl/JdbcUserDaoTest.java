package com.korshi.dao.impl;

import com.korshi.dao.pool.ConnectionPool;
import com.korshi.exception.DaoException;
import com.korshi.model.User;
import com.korshi.model.enums.Role;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class JdbcUserDaoTest {

    @Mock private ConnectionPool pool;
    @Mock private Connection connection;
    @Mock private PreparedStatement statement;
    @Mock private ResultSet resultSet;
    @Mock private ResultSet generatedKeys;

    private JdbcUserDao userDao;

    @BeforeEach
    void setUp() throws SQLException {
        userDao = new JdbcUserDao(pool);
        when(pool.getConnection()).thenReturn(connection);
    }

    @Test
    void save_setsGeneratedId() throws SQLException {
        User user = new User();
        user.setEmail("alice@example.com");
        user.setPasswordHash("hash");
        user.setFullName("Alice");
        user.setRole(Role.RENTER);
        user.setLocale("en");

        when(connection.prepareStatement(anyString(), anyInt())).thenReturn(statement);
        when(statement.getGeneratedKeys()).thenReturn(generatedKeys);
        when(generatedKeys.next()).thenReturn(true);
        when(generatedKeys.getLong(1)).thenReturn(7L);

        User saved = userDao.save(user);

        assertEquals(7L, saved.getUserId());
        verify(statement).executeUpdate();
    }

    @Test
    void findByEmail_returnsEmptyWhenNoRow() throws SQLException {
        when(connection.prepareStatement(anyString())).thenReturn(statement);
        when(statement.executeQuery()).thenReturn(resultSet);
        when(resultSet.next()).thenReturn(false);

        assertTrue(userDao.findByEmail("ghost@example.com").isEmpty());
    }

    @Test
    void findByEmail_mapsRowToUser() throws SQLException {
        when(connection.prepareStatement(anyString())).thenReturn(statement);
        when(statement.executeQuery()).thenReturn(resultSet);
        when(resultSet.next()).thenReturn(true);
        when(resultSet.getLong("user_id")).thenReturn(1L);
        when(resultSet.getString("email")).thenReturn("alice@example.com");
        when(resultSet.getString("password_hash")).thenReturn("hash");
        when(resultSet.getString("full_name")).thenReturn("Alice");
        when(resultSet.getString("phone")).thenReturn(null);
        when(resultSet.getString("role")).thenReturn("RENTER");
        when(resultSet.getString("locale")).thenReturn("en");
        when(resultSet.getBoolean("is_blocked")).thenReturn(false);
        when(resultSet.getTimestamp("created_at")).thenReturn(null);

        User user = userDao.findByEmail("alice@example.com").orElseThrow();

        assertEquals("alice@example.com", user.getEmail());
        assertEquals(Role.RENTER, user.getRole());
    }

    @Test
    void findById_wrapsSqlExceptionAsDaoException() throws SQLException {
        when(connection.prepareStatement(anyString())).thenReturn(statement);
        when(statement.executeQuery()).thenThrow(new SQLException("connection lost"));

        assertThrows(DaoException.class, () -> userDao.findById(1L));
    }

    @Test
    void count_returnsRowCount() throws SQLException {
        when(connection.prepareStatement(anyString())).thenReturn(statement);
        when(statement.executeQuery()).thenReturn(resultSet);
        when(resultSet.next()).thenReturn(true);
        when(resultSet.getLong(1)).thenReturn(42L);

        assertEquals(42L, userDao.count());
    }
}
