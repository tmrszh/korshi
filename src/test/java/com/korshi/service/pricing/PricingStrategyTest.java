package com.korshi.service.pricing;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;

class PricingStrategyTest {

    @Test
    void daily_calculatesInclusiveDayCount() {
        PricingStrategy strategy = new DailyPricingStrategy();
        BigDecimal total = strategy.calculateTotalPrice(BigDecimal.valueOf(10),
                LocalDate.of(2026, 1, 1), LocalDate.of(2026, 1, 3));

        assertEquals(BigDecimal.valueOf(30), total);
    }

    @Test
    void daily_singleDayBooking() {
        PricingStrategy strategy = new DailyPricingStrategy();
        BigDecimal total = strategy.calculateTotalPrice(BigDecimal.valueOf(10),
                LocalDate.of(2026, 1, 1), LocalDate.of(2026, 1, 1));

        assertEquals(BigDecimal.valueOf(10), total);
    }

    @Test
    void weeklyDiscount_appliesBelowSevenDays_noDiscount() {
        PricingStrategy strategy = new WeeklyDiscountPricingStrategy();
        BigDecimal total = strategy.calculateTotalPrice(BigDecimal.valueOf(10),
                LocalDate.of(2026, 1, 1), LocalDate.of(2026, 1, 5));

        assertEquals(BigDecimal.valueOf(50), total);
    }

    @Test
    void weeklyDiscount_appliesTenPercentAtSevenDaysOrMore() {
        PricingStrategy strategy = new WeeklyDiscountPricingStrategy();
        BigDecimal total = strategy.calculateTotalPrice(BigDecimal.valueOf(10),
                LocalDate.of(2026, 1, 1), LocalDate.of(2026, 1, 7));

        assertEquals(new BigDecimal("63.00"), total);
    }
}
