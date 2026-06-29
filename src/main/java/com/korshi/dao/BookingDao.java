package com.korshi.dao;

import com.korshi.model.Booking;
import com.korshi.model.TopItem;
import com.korshi.model.enums.BookingStatus;

import java.sql.Connection;
import java.util.List;
import java.util.Optional;

public interface BookingDao {

    Booking save(Connection connection, Booking booking);

    Optional<Booking> findById(Long bookingId);

    List<Booking> findByRenter(Long renterId);

    List<Booking> findByOwner(Long ownerId);

    void updateStatus(Long bookingId, BookingStatus status);

    long countAll();

    /** Returns the {@code limit} most-booked items with their booking counts, descending. */
    List<TopItem> findMostRequestedItems(int limit);
}
