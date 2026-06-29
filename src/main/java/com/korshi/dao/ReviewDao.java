package com.korshi.dao;

import com.korshi.model.Review;

import java.util.List;
import java.util.Optional;

public interface ReviewDao {

    Review save(Review review);

    List<Review> findByItem(Long itemId);

    Optional<Review> findByBooking(Long bookingId);
}
