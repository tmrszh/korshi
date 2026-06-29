package com.korshi.dao.impl;

import com.korshi.dao.BookingDao;
import com.korshi.dao.pool.ConnectionPool;
import com.korshi.exception.DaoException;
import com.korshi.model.Booking;
import com.korshi.model.TopItem;
import com.korshi.model.enums.BookingStatus;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class JdbcBookingDao implements BookingDao {

    private final ConnectionPool pool;

    public JdbcBookingDao(ConnectionPool pool) {
        this.pool = pool;
    }

    @Override
    public Booking save(Connection connection, Booking booking) {
        String sql = "INSERT INTO bookings (renter_id, copy_id, start_date, end_date, status, total_price) " +
                "VALUES (?, ?, ?, ?, ?, ?)";
        try (PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            statement.setLong(1, booking.getRenterId());
            statement.setLong(2, booking.getCopyId());
            statement.setObject(3, booking.getStartDate());
            statement.setObject(4, booking.getEndDate());
            statement.setString(5, booking.getStatus().name());
            statement.setBigDecimal(6, booking.getTotalPrice());
            statement.executeUpdate();
            try (ResultSet keys = statement.getGeneratedKeys()) {
                if (keys.next()) {
                    booking.setBookingId(keys.getLong(1));
                }
            }
            return booking;
        } catch (SQLException e) {
            throw new DaoException("Failed to save booking", e);
        }
    }

    @Override
    public Optional<Booking> findById(Long bookingId) {
        String sql = "SELECT * FROM bookings WHERE booking_id = ?";
        try (Connection connection = pool.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, bookingId);
            try (ResultSet rs = statement.executeQuery()) {
                return rs.next() ? Optional.of(map(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new DaoException("Failed to find booking", e);
        }
    }

    @Override
    public List<Booking> findByRenter(Long renterId) {
        String sql = "SELECT * FROM bookings WHERE renter_id = ? ORDER BY booking_id DESC";
        return queryList(sql, renterId);
    }

    @Override
    public List<Booking> findByOwner(Long ownerId) {
        String sql = "SELECT b.* FROM bookings b " +
                "JOIN item_copies ic ON ic.copy_id = b.copy_id " +
                "JOIN items i ON i.item_id = ic.item_id " +
                "WHERE i.owner_id = ? ORDER BY b.booking_id DESC";
        return queryList(sql, ownerId);
    }

    private List<Booking> queryList(String sql, Long id) {
        List<Booking> bookings = new ArrayList<>();
        try (Connection connection = pool.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, id);
            try (ResultSet rs = statement.executeQuery()) {
                while (rs.next()) {
                    bookings.add(map(rs));
                }
            }
            return bookings;
        } catch (SQLException e) {
            throw new DaoException("Failed to list bookings", e);
        }
    }

    @Override
    public void updateStatus(Long bookingId, BookingStatus status) {
        String sql = "UPDATE bookings SET status = ? WHERE booking_id = ?";
        try (Connection connection = pool.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, status.name());
            statement.setLong(2, bookingId);
            statement.executeUpdate();
        } catch (SQLException e) {
            throw new DaoException("Failed to update booking status", e);
        }
    }

    @Override
    public long countAll() {
        String sql = "SELECT COUNT(*) FROM bookings";
        try (Connection connection = pool.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet rs = statement.executeQuery()) {
            rs.next();
            return rs.getLong(1);
        } catch (SQLException e) {
            throw new DaoException("Failed to count bookings", e);
        }
    }

    @Override
    public List<TopItem> findMostRequestedItems(int limit) {
        String sql = "SELECT i.item_id, i.title, COUNT(*) AS cnt FROM bookings b " +
                "JOIN item_copies ic ON ic.copy_id = b.copy_id " +
                "JOIN items i ON i.item_id = ic.item_id " +
                "GROUP BY i.item_id, i.title ORDER BY cnt DESC LIMIT ?";
        List<TopItem> result = new ArrayList<>();
        try (Connection connection = pool.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, limit);
            try (ResultSet rs = statement.executeQuery()) {
                while (rs.next()) {
                    result.add(new TopItem(rs.getLong("item_id"), rs.getString("title"), rs.getLong("cnt")));
                }
            }
            return result;
        } catch (SQLException e) {
            throw new DaoException("Failed to compute most requested items", e);
        }
    }

    private Booking map(ResultSet rs) throws SQLException {
        Booking booking = Booking.builder()
                .renterId(rs.getLong("renter_id"))
                .copyId(rs.getLong("copy_id"))
                .startDate(rs.getObject("start_date", java.time.LocalDate.class))
                .endDate(rs.getObject("end_date", java.time.LocalDate.class))
                .totalPrice(rs.getBigDecimal("total_price"))
                .status(BookingStatus.valueOf(rs.getString("status")))
                .build();
        booking.setBookingId(rs.getLong("booking_id"));
        if (rs.getTimestamp("created_at") != null) {
            booking.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());
        }
        return booking;
    }
}
