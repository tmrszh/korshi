package com.korshi.service;

import com.korshi.model.Booking;

import java.time.LocalDate;
import java.util.List;

public interface BookingService {

    /**
     * Creates a booking for the given item: locks the first available copy,
     * computes the total price, marks the copy as reserved, and records a
     * simulated payment — all within a single JDBC transaction.
     *
     * @param renterId id of the user requesting the rental
     * @param itemId   id of the item to rent
     * @param startDate rental start date (inclusive)
     * @param endDate   rental end date (inclusive)
     * @return the created booking
     * @throws com.korshi.exception.ServiceException if no copy of the item is currently available
     */
    Booking createBooking(Long renterId, Long itemId, LocalDate startDate, LocalDate endDate);

    void approveBooking(Long bookingId);

    void markReturned(Long bookingId);

    void cancelBooking(Long bookingId);

    List<Booking> getByRenter(Long renterId);

    List<Booking> getByOwner(Long ownerId);

    long countAllBookings();

    /** Top item titles by booking count, descending — used for the admin dashboard. */
    List<com.korshi.model.TopItem> getMostRequestedItems(int limit);
}
