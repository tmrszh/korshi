package com.korshi.model;

import com.korshi.model.enums.BookingStatus;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class BookingBuilderTest {

    @Test
    void build_defaultsStatusToPending() {
        Booking booking = Booking.builder()
                .renterId(1L)
                .copyId(2L)
                .startDate(LocalDate.of(2026, 1, 1))
                .endDate(LocalDate.of(2026, 1, 3))
                .totalPrice(BigDecimal.TEN)
                .build();

        assertEquals(BookingStatus.PENDING, booking.getStatus());
    }

    @Test
    void build_throwsWhenRequiredFieldMissing() {
        assertThrows(IllegalStateException.class, () -> Booking.builder()
                .renterId(1L)
                .startDate(LocalDate.of(2026, 1, 1))
                .endDate(LocalDate.of(2026, 1, 3))
                .build());
    }

    @Test
    void build_throwsWhenEndDateBeforeStartDate() {
        assertThrows(IllegalArgumentException.class, () -> Booking.builder()
                .renterId(1L)
                .copyId(2L)
                .startDate(LocalDate.of(2026, 1, 5))
                .endDate(LocalDate.of(2026, 1, 1))
                .build());
    }
}
