package com.korshi.model;

import com.korshi.model.enums.BookingStatus;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Booking is constructed via {@link Builder} (Builder design pattern) because
 * it has several required fields plus derived ones (totalPrice, status)
 * that should not be set directly by callers when first created.
 */
public class Booking {

    private Long bookingId;
    private Long renterId;
    private Long copyId;
    private LocalDate startDate;
    private LocalDate endDate;
    private BookingStatus status;
    private BigDecimal totalPrice;
    private LocalDateTime createdAt;

    private Booking() { }

    public Long getBookingId() { return bookingId; }
    public void setBookingId(Long bookingId) { this.bookingId = bookingId; }

    public Long getRenterId() { return renterId; }
    public Long getCopyId() { return copyId; }
    public LocalDate getStartDate() { return startDate; }
    public LocalDate getEndDate() { return endDate; }
    public BookingStatus getStatus() { return status; }
    public void setStatus(BookingStatus status) { this.status = status; }
    public BigDecimal getTotalPrice() { return totalPrice; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {
        private final Booking booking = new Booking();

        public Builder renterId(Long renterId) { booking.renterId = renterId; return this; }
        public Builder copyId(Long copyId) { booking.copyId = copyId; return this; }
        public Builder startDate(LocalDate startDate) { booking.startDate = startDate; return this; }
        public Builder endDate(LocalDate endDate) { booking.endDate = endDate; return this; }
        public Builder totalPrice(BigDecimal totalPrice) { booking.totalPrice = totalPrice; return this; }
        public Builder status(BookingStatus status) { booking.status = status; return this; }

        public Booking build() {
            if (booking.renterId == null || booking.copyId == null
                    || booking.startDate == null || booking.endDate == null) {
                throw new IllegalStateException("renterId, copyId, startDate and endDate are required");
            }
            if (booking.endDate.isBefore(booking.startDate)) {
                throw new IllegalArgumentException("endDate must not be before startDate");
            }
            if (booking.status == null) {
                booking.status = BookingStatus.PENDING;
            }
            return booking;
        }
    }
}
