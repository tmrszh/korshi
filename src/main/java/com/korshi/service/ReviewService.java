package com.korshi.service;

import com.korshi.model.Review;

import java.util.List;

public interface ReviewService {

    /**
     * Leaves a review for a completed rental.
     *
     * @param bookingId id of the booking being reviewed; must be in RETURNED status and not yet reviewed
     * @param renterId  id of the renter leaving the review (must be the booking's renter)
     * @param rating    rating from 1 to 5
     * @param comment   free-text feedback, HTML-escaped before storage
     * @return the persisted review
     * @throws com.korshi.exception.ServiceException if the booking is not eligible for review
     */
    Review leaveReview(Long bookingId, Long renterId, int rating, String comment);

    List<Review> getByItem(Long itemId);

    double getAverageRating(Long itemId);

    boolean isReviewed(Long bookingId);
}
