package com.korshi.service;

import com.korshi.dao.BookingDao;
import com.korshi.dao.ItemCopyDao;
import com.korshi.dao.ReviewDao;
import com.korshi.exception.NotFoundException;
import com.korshi.exception.ServiceException;
import com.korshi.model.Booking;
import com.korshi.model.ItemCopy;
import com.korshi.model.Review;
import com.korshi.model.enums.BookingStatus;
import com.korshi.service.impl.ReviewServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ReviewServiceImplTest {

    @Mock private ReviewDao reviewDao;
    @Mock private BookingDao bookingDao;
    @Mock private ItemCopyDao itemCopyDao;

    private ReviewServiceImpl reviewService;

    @BeforeEach
    void setUp() {
        reviewService = new ReviewServiceImpl(reviewDao, bookingDao, itemCopyDao);
    }

    private Booking returnedBooking() {
        Booking booking = Booking.builder()
                .renterId(7L).copyId(5L)
                .startDate(LocalDate.of(2026, 1, 1)).endDate(LocalDate.of(2026, 1, 2))
                .totalPrice(BigDecimal.TEN).status(BookingStatus.RETURNED)
                .build();
        booking.setBookingId(42L);
        return booking;
    }

    @Test
    void leaveReview_savesReviewForReturnedBooking() {
        when(bookingDao.findById(42L)).thenReturn(Optional.of(returnedBooking()));
        when(reviewDao.findByBooking(42L)).thenReturn(Optional.empty());
        ItemCopy copy = new ItemCopy();
        copy.setItemId(9L);
        when(itemCopyDao.findById(5L)).thenReturn(Optional.of(copy));
        when(reviewDao.save(any(Review.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Review review = reviewService.leaveReview(42L, 7L, 5, "Great!");

        assertEquals(9L, review.getItemId());
        assertEquals(5, review.getRating());
        verify(reviewDao).save(any(Review.class));
    }

    @Test
    void leaveReview_rejectsInvalidRating() {
        assertThrows(ServiceException.class, () -> reviewService.leaveReview(42L, 7L, 6, "x"));
        assertThrows(ServiceException.class, () -> reviewService.leaveReview(42L, 7L, 0, "x"));
        verifyNoInteractions(bookingDao);
    }

    @Test
    void leaveReview_rejectsWhenNotBookingOwner() {
        when(bookingDao.findById(42L)).thenReturn(Optional.of(returnedBooking()));

        assertThrows(ServiceException.class, () -> reviewService.leaveReview(42L, 999L, 5, "x"));
    }

    @Test
    void leaveReview_rejectsWhenBookingNotReturned() {
        Booking pending = Booking.builder()
                .renterId(7L).copyId(5L)
                .startDate(LocalDate.of(2026, 1, 1)).endDate(LocalDate.of(2026, 1, 2))
                .totalPrice(BigDecimal.TEN).status(BookingStatus.PENDING)
                .build();
        pending.setBookingId(42L);
        when(bookingDao.findById(42L)).thenReturn(Optional.of(pending));

        assertThrows(ServiceException.class, () -> reviewService.leaveReview(42L, 7L, 5, "x"));
    }

    @Test
    void leaveReview_rejectsDuplicateReview() {
        when(bookingDao.findById(42L)).thenReturn(Optional.of(returnedBooking()));
        when(reviewDao.findByBooking(42L)).thenReturn(Optional.of(new Review()));

        assertThrows(ServiceException.class, () -> reviewService.leaveReview(42L, 7L, 5, "x"));
        verify(reviewDao, never()).save(any());
    }

    @Test
    void leaveReview_throwsWhenBookingMissing() {
        when(bookingDao.findById(42L)).thenReturn(Optional.empty());

        assertThrows(NotFoundException.class, () -> reviewService.leaveReview(42L, 7L, 5, "x"));
    }

    @Test
    void getAverageRating_returnsZeroWhenNoReviews() {
        when(reviewDao.findByItem(9L)).thenReturn(List.of());

        assertEquals(0.0, reviewService.getAverageRating(9L));
    }

    @Test
    void getAverageRating_computesMeanOfRatings() {
        Review r1 = new Review(); r1.setRating(4);
        Review r2 = new Review(); r2.setRating(2);
        when(reviewDao.findByItem(9L)).thenReturn(List.of(r1, r2));

        assertEquals(3.0, reviewService.getAverageRating(9L));
    }

    @Test
    void isReviewed_reflectsDaoLookup() {
        when(reviewDao.findByBooking(42L)).thenReturn(Optional.of(new Review()));
        assertTrue(reviewService.isReviewed(42L));

        when(reviewDao.findByBooking(43L)).thenReturn(Optional.empty());
        assertFalse(reviewService.isReviewed(43L));
    }
}
