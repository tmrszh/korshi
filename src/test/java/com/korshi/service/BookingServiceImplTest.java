package com.korshi.service;

import com.korshi.dao.BookingDao;
import com.korshi.dao.ItemCopyDao;
import com.korshi.dao.ItemDao;
import com.korshi.dao.PaymentDao;
import com.korshi.dao.pool.ConnectionPool;
import com.korshi.exception.ServiceException;
import com.korshi.model.Booking;
import com.korshi.model.Item;
import com.korshi.model.ItemCopy;
import com.korshi.model.enums.BookingStatus;
import com.korshi.model.enums.CopyStatus;
import com.korshi.service.impl.BookingServiceImpl;
import com.korshi.service.pricing.DailyPricingStrategy;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.sql.Connection;
import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BookingServiceImplTest {

    @Mock private ConnectionPool pool;
    @Mock private BookingDao bookingDao;
    @Mock private ItemCopyDao itemCopyDao;
    @Mock private ItemDao itemDao;
    @Mock private PaymentDao paymentDao;
    @Mock private Connection connection;

    private BookingServiceImpl bookingService;

    @BeforeEach
    void setUp() {
        bookingService = new BookingServiceImpl(pool, bookingDao, itemCopyDao, itemDao, paymentDao,
                new DailyPricingStrategy());
    }

    @Test
    void createBooking_happyPath_commitsTransaction() throws Exception {
        Item item = new Item();
        item.setItemId(1L);
        item.setPricePerDay(BigDecimal.valueOf(10));
        when(itemDao.findById(1L)).thenReturn(Optional.of(item));
        when(pool.getConnection()).thenReturn(connection);

        ItemCopy copy = new ItemCopy();
        copy.setCopyId(5L);
        copy.setStatus(CopyStatus.AVAILABLE);
        when(itemCopyDao.findFirstAvailableForUpdate(connection, 1L)).thenReturn(Optional.of(copy));

        when(bookingDao.save(eq(connection), any(Booking.class))).thenAnswer(invocation -> {
            Booking b = invocation.getArgument(1);
            b.setBookingId(42L);
            return b;
        });

        Booking result = bookingService.createBooking(7L, 1L, LocalDate.of(2026, 1, 1), LocalDate.of(2026, 1, 2));

        assertEquals(42L, result.getBookingId());
        assertEquals(BigDecimal.valueOf(20), result.getTotalPrice());
        verify(itemCopyDao).updateStatus(connection, 5L, CopyStatus.RESERVED);
        verify(connection).commit();
        verify(connection, never()).rollback();
    }

    @Test
    void createBooking_throwsAndRollsBackWhenNoCopyAvailable() throws Exception {
        Item item = new Item();
        item.setItemId(1L);
        item.setPricePerDay(BigDecimal.valueOf(10));
        when(itemDao.findById(1L)).thenReturn(Optional.of(item));
        when(pool.getConnection()).thenReturn(connection);
        when(itemCopyDao.findFirstAvailableForUpdate(connection, 1L)).thenReturn(Optional.empty());

        assertThrows(ServiceException.class, () ->
                bookingService.createBooking(7L, 1L, LocalDate.of(2026, 1, 1), LocalDate.of(2026, 1, 2)));

        verify(connection).rollback();
        verify(connection, never()).commit();
    }

    @Test
    void cancelBooking_rejectsNonPendingBooking() {
        Booking booking = Booking.builder()
                .renterId(7L).copyId(5L)
                .startDate(LocalDate.of(2026, 1, 1)).endDate(LocalDate.of(2026, 1, 2))
                .totalPrice(BigDecimal.TEN).status(BookingStatus.APPROVED)
                .build();
        booking.setBookingId(42L);
        when(bookingDao.findById(42L)).thenReturn(Optional.of(booking));

        assertThrows(ServiceException.class, () -> bookingService.cancelBooking(42L));
        verify(bookingDao, never()).updateStatus(any(), any());
    }

    @Test
    void countAllBookings_delegatesToDao() {
        when(bookingDao.countAll()).thenReturn(11L);

        assertEquals(11L, bookingService.countAllBookings());
    }

    @Test
    void getMostRequestedItems_delegatesToDao() {
        var topItem = new com.korshi.model.TopItem(1L, "Drill", 3L);
        when(bookingDao.findMostRequestedItems(5)).thenReturn(java.util.List.of(topItem));

        var result = bookingService.getMostRequestedItems(5);

        assertEquals(1, result.size());
        assertEquals("Drill", result.get(0).getTitle());
    }
}
