package com.korshi.service.impl;

import com.korshi.dao.BookingDao;
import com.korshi.dao.ItemCopyDao;
import com.korshi.dao.ItemDao;
import com.korshi.dao.PaymentDao;
import com.korshi.dao.pool.ConnectionPool;
import com.korshi.exception.NotFoundException;
import com.korshi.exception.ServiceException;
import com.korshi.model.Booking;
import com.korshi.model.Item;
import com.korshi.model.ItemCopy;
import com.korshi.model.Payment;
import com.korshi.model.enums.BookingStatus;
import com.korshi.model.enums.CopyStatus;
import com.korshi.model.enums.PaymentStatus;
import com.korshi.service.BookingService;
import com.korshi.service.pricing.PricingStrategy;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public class BookingServiceImpl implements BookingService {

    private static final Logger log = LoggerFactory.getLogger(BookingServiceImpl.class);

    private final ConnectionPool pool;
    private final BookingDao bookingDao;
    private final ItemCopyDao itemCopyDao;
    private final ItemDao itemDao;
    private final PaymentDao paymentDao;
    private final PricingStrategy pricingStrategy;

    public BookingServiceImpl(ConnectionPool pool, BookingDao bookingDao, ItemCopyDao itemCopyDao,
                               ItemDao itemDao, PaymentDao paymentDao, PricingStrategy pricingStrategy) {
        this.pool = pool;
        this.bookingDao = bookingDao;
        this.itemCopyDao = itemCopyDao;
        this.itemDao = itemDao;
        this.paymentDao = paymentDao;
        this.pricingStrategy = pricingStrategy;
    }

    @Override
    public Booking createBooking(Long renterId, Long itemId, LocalDate startDate, LocalDate endDate) {
        Item item = itemDao.findById(itemId).orElseThrow(() -> new NotFoundException("Item not found: " + itemId));

        try (Connection connection = pool.getConnection()) {
            connection.setAutoCommit(false);
            try {
                ItemCopy copy = itemCopyDao.findFirstAvailableForUpdate(connection, itemId)
                        .orElseThrow(() -> new ServiceException("No available copy for item " + itemId));

                BigDecimal totalPrice = pricingStrategy.calculateTotalPrice(item.getPricePerDay(), startDate, endDate);

                Booking booking = Booking.builder()
                        .renterId(renterId)
                        .copyId(copy.getCopyId())
                        .startDate(startDate)
                        .endDate(endDate)
                        .totalPrice(totalPrice)
                        .status(BookingStatus.PENDING)
                        .build();
                Booking saved = bookingDao.save(connection, booking);

                itemCopyDao.updateStatus(connection, copy.getCopyId(), CopyStatus.RESERVED);

                Payment payment = new Payment();
                payment.setBookingId(saved.getBookingId());
                payment.setAmount(totalPrice);
                payment.setStatus(PaymentStatus.PAID);
                payment.setPaidAt(LocalDateTime.now());
                paymentDao.save(connection, payment);

                connection.commit();
                log.info("Created booking {} for renter {} item {}", saved.getBookingId(), renterId, itemId);
                return saved;
            } catch (RuntimeException e) {
                connection.rollback();
                throw e;
            }
        } catch (SQLException e) {
            throw new ServiceException("Failed to create booking due to a database error", e);
        }
    }

    @Override
    public void approveBooking(Long bookingId) {
        bookingDao.updateStatus(bookingId, BookingStatus.APPROVED);
    }

    @Override
    public void markReturned(Long bookingId) {
        Booking booking = bookingDao.findById(bookingId)
                .orElseThrow(() -> new NotFoundException("Booking not found: " + bookingId));
        bookingDao.updateStatus(bookingId, BookingStatus.RETURNED);
        try (Connection connection = pool.getConnection()) {
            itemCopyDao.updateStatus(connection, booking.getCopyId(), CopyStatus.AVAILABLE);
        } catch (SQLException e) {
            throw new ServiceException("Failed to free up item copy after return", e);
        }
    }

    @Override
    public void cancelBooking(Long bookingId) {
        Booking booking = bookingDao.findById(bookingId)
                .orElseThrow(() -> new NotFoundException("Booking not found: " + bookingId));
        if (booking.getStatus() != BookingStatus.PENDING) {
            throw new ServiceException("Only pending bookings can be cancelled");
        }
        bookingDao.updateStatus(bookingId, BookingStatus.CANCELLED);
        try (Connection connection = pool.getConnection()) {
            itemCopyDao.updateStatus(connection, booking.getCopyId(), CopyStatus.AVAILABLE);
        } catch (SQLException e) {
            throw new ServiceException("Failed to free up item copy after cancellation", e);
        }
    }

    @Override
    public List<Booking> getByRenter(Long renterId) {
        return bookingDao.findByRenter(renterId);
    }

    @Override
    public List<Booking> getByOwner(Long ownerId) {
        return bookingDao.findByOwner(ownerId);
    }

    @Override
    public long countAllBookings() {
        return bookingDao.countAll();
    }

    @Override
    public List<com.korshi.model.TopItem> getMostRequestedItems(int limit) {
        return bookingDao.findMostRequestedItems(limit);
    }
}
