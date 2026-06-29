package com.korshi.service.pricing;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Strategy pattern: encapsulates the algorithm used to compute the total
 * price of a booking, allowing different pricing rules (plain daily rate,
 * weekly discount, etc.) to be swapped without changing {@code BookingService}.
 */
public interface PricingStrategy {

    BigDecimal calculateTotalPrice(BigDecimal pricePerDay, LocalDate startDate, LocalDate endDate);
}
