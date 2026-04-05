package com.ranjan.fms.dto;

import com.ranjan.fms.model.RecordType;

import java.math.BigDecimal;

public record CategoryTotalResponse(
        String category,
        RecordType type,
        BigDecimal total
) {
}
