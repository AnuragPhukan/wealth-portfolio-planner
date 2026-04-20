package com.wealth.portfolio.analytics.dto;

import java.math.BigDecimal;

public record AllocationSlice(
    String label,
    BigDecimal value,
    BigDecimal percentage
) {
}
