package com.korshi.service.pricing;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

/** Plain daily-rate pricing: price = pricePerDay * number of days (inclusive of start day). */
public class DailyPricingStrategy implements PricingStrategy {

    @Override
    public BigDecimal calculateTotalPrice(BigDecimal pricePerDay, LocalDate startDate, LocalDate endDate) {
        long days = ChronoUnit.DAYS.between(startDate, endDate) + 1;
        return pricePerDay.multiply(BigDecimal.valueOf(days));
    }
}
