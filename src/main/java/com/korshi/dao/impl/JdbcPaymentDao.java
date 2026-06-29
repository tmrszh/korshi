package com.korshi.dao.impl;

import com.korshi.dao.PaymentDao;
import com.korshi.exception.DaoException;
import com.korshi.model.Payment;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;

public class JdbcPaymentDao implements PaymentDao {

    @Override
    public Payment save(Connection connection, Payment payment) {
        String sql = "INSERT INTO payments (booking_id, amount, status, paid_at) VALUES (?, ?, ?, ?)";
        try (PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            statement.setLong(1, payment.getBookingId());
            statement.setBigDecimal(2, payment.getAmount());
            statement.setString(3, payment.getStatus().name());
            statement.setTimestamp(4, payment.getPaidAt() != null ? Timestamp.valueOf(payment.getPaidAt()) : null);
            statement.executeUpdate();
            try (ResultSet keys = statement.getGeneratedKeys()) {
                if (keys.next()) {
                    payment.setPaymentId(keys.getLong(1));
                }
            }
            return payment;
        } catch (SQLException e) {
            throw new DaoException("Failed to save payment", e);
        }
    }
}
