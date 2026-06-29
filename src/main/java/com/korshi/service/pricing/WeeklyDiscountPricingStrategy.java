package com.korshi.service.pricing;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

/** Applies a 10% discount once a booking spans 7 days or more, to reward longer rentals. */
public class WeeklyDiscountPricingStrategy implements PricingStrategy {

    private static final BigDecimal DISCOUNT_THRESHOLD_DAYS = BigDecimal.valueOf(7);
    private static final BigDecimal DISCOUNT_RATE = BigDecimal.valueOf(0.10);

    @Override
    public BigDecimal calculateTotalPrice(BigDecimal pricePerDay, LocalDate startDate, LocalDate endDate) {
        long days = ChronoUnit.DAYS.between(startDate, endDate) + 1;
        BigDecimal total = pricePerDay.multiply(BigDecimal.valueOf(days));
        if (BigDecimal.valueOf(days).compareTo(DISCOUNT_THRESHOLD_DAYS) >= 0) {
            total = total.subtract(total.multiply(DISCOUNT_RATE)).setScale(2, RoundingMode.HALF_UP);
        }
        return total;
    }
}
