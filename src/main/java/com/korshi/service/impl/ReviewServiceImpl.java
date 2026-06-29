package com.korshi.service.impl;

import com.korshi.dao.BookingDao;
import com.korshi.dao.ItemCopyDao;
import com.korshi.dao.ReviewDao;
import com.korshi.exception.NotFoundException;
import com.korshi.exception.ServiceException;
import com.korshi.model.Booking;
import com.korshi.model.ItemCopy;
import com.korshi.model.Review;
import com.korshi.model.enums.BookingStatus;
import com.korshi.service.ReviewService;
import com.korshi.util.InputSanitizer;

import java.util.List;

public class ReviewServiceImpl implements ReviewService {

    private final ReviewDao reviewDao;
    private final BookingDao bookingDao;
    private final ItemCopyDao itemCopyDao;

    public ReviewServiceImpl(ReviewDao reviewDao, BookingDao bookingDao, ItemCopyDao itemCopyDao) {
        this.reviewDao = reviewDao;
        this.bookingDao = bookingDao;
        this.itemCopyDao = itemCopyDao;
    }

    @Override
    public Review leaveReview(Long bookingId, Long renterId, int rating, String comment) {
        if (rating < 1 || rating > 5) {
            throw new ServiceException("Rating must be between 1 and 5");
        }
        Booking booking = bookingDao.findById(bookingId)
                .orElseThrow(() -> new NotFoundException("Booking not found: " + bookingId));
        if (!booking.getRenterId().equals(renterId)) {
            throw new ServiceException("You can only review your own bookings");
        }
        if (booking.getStatus() != BookingStatus.RETURNED) {
            throw new ServiceException("Only completed (returned) bookings can be reviewed");
        }
        if (reviewDao.findByBooking(bookingId).isPresent()) {
            throw new ServiceException("This booking has already been reviewed");
        }

        ItemCopy copy = itemCopyDao.findById(booking.getCopyId())
                .orElseThrow(() -> new NotFoundException("Item copy not found"));

        Review review = new Review();
        review.setBookingId(bookingId);
        review.setRenterId(renterId);
        review.setItemId(copy.getItemId());
        review.setRating(rating);
        review.setComment(InputSanitizer.escapeHtml(comment));
        return reviewDao.save(review);
    }

    @Override
    public List<Review> getByItem(Long itemId) {
        return reviewDao.findByItem(itemId);
    }

    @Override
    public double getAverageRating(Long itemId) {
        List<Review> reviews = reviewDao.findByItem(itemId);
        if (reviews.isEmpty()) {
            return 0.0;
        }
        return reviews.stream().mapToInt(Review::getRating).average().orElse(0.0);
    }

    @Override
    public boolean isReviewed(Long bookingId) {
        return reviewDao.findByBooking(bookingId).isPresent();
    }
}
