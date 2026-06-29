package com.korshi.dao.impl;

import com.korshi.dao.pool.ConnectionPool;
import com.korshi.model.Booking;
import com.korshi.model.enums.BookingStatus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class JdbcBookingDaoTest {

    @Mock private ConnectionPool pool;
    @Mock private Connection connection;
    @Mock private PreparedStatement statement;
    @Mock private ResultSet resultSet;
    @Mock private ResultSet generatedKeys;

    private JdbcBookingDao bookingDao;

    @BeforeEach
    void setUp() {
        bookingDao = new JdbcBookingDao(pool);
    }

    @Test
    void save_setsGeneratedBookingId() throws SQLException {
        when(connection.prepareStatement(anyString(), anyInt())).thenReturn(statement);
        when(statement.getGeneratedKeys()).thenReturn(generatedKeys);
        when(generatedKeys.next()).thenReturn(true);
        when(generatedKeys.getLong(1)).thenReturn(99L);

        Booking booking = Booking.builder()
                .renterId(1L).copyId(2L)
                .startDate(LocalDate.of(2026, 1, 1)).endDate(LocalDate.of(2026, 1, 2))
                .totalPrice(BigDecimal.TEN)
                .build();

        Booking saved = bookingDao.save(connection, booking);

        assertEquals(99L, saved.getBookingId());
    }

    @Test
    void findById_mapsRow() throws SQLException {
        when(pool.getConnection()).thenReturn(connection);
        when(connection.prepareStatement(anyString())).thenReturn(statement);
        when(statement.executeQuery()).thenReturn(resultSet);
        when(resultSet.next()).thenReturn(true);
        when(resultSet.getLong("renter_id")).thenReturn(1L);
        when(resultSet.getLong("copy_id")).thenReturn(2L);
        when(resultSet.getObject("start_date", LocalDate.class)).thenReturn(LocalDate.of(2026, 1, 1));
        when(resultSet.getObject("end_date", LocalDate.class)).thenReturn(LocalDate.of(2026, 1, 3));
        when(resultSet.getBigDecimal("total_price")).thenReturn(BigDecimal.TEN);
        when(resultSet.getString("status")).thenReturn("PENDING");
        when(resultSet.getLong("booking_id")).thenReturn(5L);
        when(resultSet.getTimestamp("created_at")).thenReturn(null);

        Booking booking = bookingDao.findById(5L).orElseThrow();

        assertEquals(BookingStatus.PENDING, booking.getStatus());
        assertEquals(5L, booking.getBookingId());
    }

    @Test
    void findById_returnsEmptyWhenMissing() throws SQLException {
        when(pool.getConnection()).thenReturn(connection);
        when(connection.prepareStatement(anyString())).thenReturn(statement);
        when(statement.executeQuery()).thenReturn(resultSet);
        when(resultSet.next()).thenReturn(false);

        assertTrue(bookingDao.findById(404L).isEmpty());
    }

    @Test
    void updateStatus_executesUpdateWithNewStatus() throws SQLException {
        when(pool.getConnection()).thenReturn(connection);
        when(connection.prepareStatement(anyString())).thenReturn(statement);

        bookingDao.updateStatus(5L, BookingStatus.APPROVED);

        verify(statement).setString(1, "APPROVED");
        verify(statement).setLong(2, 5L);
        verify(statement).executeUpdate();
    }

    @Test
    void countAll_returnsRowCount() throws SQLException {
        when(pool.getConnection()).thenReturn(connection);
        when(connection.prepareStatement(anyString())).thenReturn(statement);
        when(statement.executeQuery()).thenReturn(resultSet);
        when(resultSet.next()).thenReturn(true);
        when(resultSet.getLong(1)).thenReturn(7L);

        assertEquals(7L, bookingDao.countAll());
    }

    @Test
    void findMostRequestedItems_mapsRowsToTopItem() throws SQLException {
        when(pool.getConnection()).thenReturn(connection);
        when(connection.prepareStatement(anyString())).thenReturn(statement);
        when(statement.executeQuery()).thenReturn(resultSet);
        when(resultSet.next()).thenReturn(true, false);
        when(resultSet.getLong("item_id")).thenReturn(1L);
        when(resultSet.getString("title")).thenReturn("Drill");
        when(resultSet.getLong("cnt")).thenReturn(3L);

        var result = bookingDao.findMostRequestedItems(5);

        assertEquals(1, result.size());
        assertEquals("Drill", result.get(0).getTitle());
        assertEquals(3L, result.get(0).getBookingCount());
        verify(statement).setInt(1, 5);
    }
}
