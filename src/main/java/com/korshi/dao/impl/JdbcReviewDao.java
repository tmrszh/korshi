package com.korshi.dao.impl;

import com.korshi.dao.ReviewDao;
import com.korshi.dao.pool.ConnectionPool;
import com.korshi.exception.DaoException;
import com.korshi.model.Review;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class JdbcReviewDao implements ReviewDao {

    private final ConnectionPool pool;

    public JdbcReviewDao(ConnectionPool pool) {
        this.pool = pool;
    }

    @Override
    public Review save(Review review) {
        String sql = "INSERT INTO reviews (booking_id, renter_id, item_id, rating, comment) VALUES (?, ?, ?, ?, ?)";
        try (Connection connection = pool.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            statement.setLong(1, review.getBookingId());
            statement.setLong(2, review.getRenterId());
            statement.setLong(3, review.getItemId());
            statement.setInt(4, review.getRating());
            statement.setString(5, review.getComment());
            statement.executeUpdate();
            try (ResultSet keys = statement.getGeneratedKeys()) {
                if (keys.next()) {
                    review.setReviewId(keys.getLong(1));
                }
            }
            return review;
        } catch (SQLException e) {
            throw new DaoException("Failed to save review", e);
        }
    }

    @Override
    public List<Review> findByItem(Long itemId) {
        String sql = "SELECT * FROM reviews WHERE item_id = ? ORDER BY review_id DESC";
        List<Review> reviews = new ArrayList<>();
        try (Connection connection = pool.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, itemId);
            try (ResultSet rs = statement.executeQuery()) {
                while (rs.next()) {
                    Review review = new Review();
                    review.setReviewId(rs.getLong("review_id"));
                    review.setBookingId(rs.getLong("booking_id"));
                    review.setRenterId(rs.getLong("renter_id"));
                    review.setItemId(rs.getLong("item_id"));
                    review.setRating(rs.getInt("rating"));
                    review.setComment(rs.getString("comment"));
                    if (rs.getTimestamp("created_at") != null) {
                        review.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());
                    }
                    reviews.add(review);
                }
            }
            return reviews;
        } catch (SQLException e) {
            throw new DaoException("Failed to list reviews", e);
        }
    }

    @Override
    public Optional<Review> findByBooking(Long bookingId) {
        String sql = "SELECT * FROM reviews WHERE booking_id = ?";
        try (Connection connection = pool.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, bookingId);
            try (ResultSet rs = statement.executeQuery()) {
                if (!rs.next()) {
                    return Optional.empty();
                }
                Review review = new Review();
                review.setReviewId(rs.getLong("review_id"));
                review.setBookingId(rs.getLong("booking_id"));
                review.setRenterId(rs.getLong("renter_id"));
                review.setItemId(rs.getLong("item_id"));
                review.setRating(rs.getInt("rating"));
                review.setComment(rs.getString("comment"));
                return Optional.of(review);
            }
        } catch (SQLException e) {
            throw new DaoException("Failed to find review by booking", e);
        }
    }
}
