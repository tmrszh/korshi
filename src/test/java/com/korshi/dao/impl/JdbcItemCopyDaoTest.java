package com.korshi.dao.impl;

import com.korshi.dao.pool.ConnectionPool;
import com.korshi.model.ItemCopy;
import com.korshi.model.enums.CopyStatus;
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
class JdbcItemCopyDaoTest {

    @Mock private ConnectionPool pool;
    @Mock private Connection connection;
    @Mock private PreparedStatement statement;
    @Mock private ResultSet resultSet;

    private JdbcItemCopyDao itemCopyDao;

    @BeforeEach
    void setUp() {
        itemCopyDao = new JdbcItemCopyDao(pool);
    }

    @Test
    void findFirstAvailableForUpdate_returnsCopyWhenAvailable() throws SQLException {
        when(connection.prepareStatement(anyString())).thenReturn(statement);
        when(statement.executeQuery()).thenReturn(resultSet);
        when(resultSet.next()).thenReturn(true);
        when(resultSet.getLong("copy_id")).thenReturn(5L);
        when(resultSet.getLong("item_id")).thenReturn(1L);
        when(resultSet.getString("inventory_number")).thenReturn("DRL-001");
        when(resultSet.getString("status")).thenReturn("AVAILABLE");

        ItemCopy copy = itemCopyDao.findFirstAvailableForUpdate(connection, 1L).orElseThrow();

        assertEquals(5L, copy.getCopyId());
        assertEquals(CopyStatus.AVAILABLE, copy.getStatus());
    }

    @Test
    void findFirstAvailableForUpdate_returnsEmptyWhenNoneAvailable() throws SQLException {
        when(connection.prepareStatement(anyString())).thenReturn(statement);
        when(statement.executeQuery()).thenReturn(resultSet);
        when(resultSet.next()).thenReturn(false);

        assertTrue(itemCopyDao.findFirstAvailableForUpdate(connection, 1L).isEmpty());
    }

    @Test
    void updateStatus_executesUpdateWithGivenStatus() throws SQLException {
        when(connection.prepareStatement(anyString())).thenReturn(statement);

        itemCopyDao.updateStatus(connection, 5L, CopyStatus.RESERVED);

        verify(statement).setString(1, "RESERVED");
        verify(statement).setLong(2, 5L);
        verify(statement).executeUpdate();
    }

    @Test
    void findByItem_mapsMultipleRows() throws SQLException {
        when(pool.getConnection()).thenReturn(connection);
        when(connection.prepareStatement(anyString())).thenReturn(statement);
        when(statement.executeQuery()).thenReturn(resultSet);
        when(resultSet.next()).thenReturn(true, true, false);
        when(resultSet.getLong("copy_id")).thenReturn(1L, 2L);
        when(resultSet.getLong("item_id")).thenReturn(1L, 1L);
        when(resultSet.getString("inventory_number")).thenReturn("A-1", "A-2");
        when(resultSet.getString("status")).thenReturn("AVAILABLE", "RENTED");

        var copies = itemCopyDao.findByItem(1L);

        assertEquals(2, copies.size());
    }
}
