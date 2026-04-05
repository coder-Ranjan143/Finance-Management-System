package com.ranjan.fms.dto;

import java.math.BigDecimal;
import java.time.YearMonth;

public record TrendPointResponse(
        YearMonth period,
        BigDecimal income,
        BigDecimal expenses,
        BigDecimal net
) {
}
