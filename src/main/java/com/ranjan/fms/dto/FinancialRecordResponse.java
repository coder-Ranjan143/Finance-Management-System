package com.ranjan.fms.dto;

import com.ranjan.fms.model.RecordType;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

public record FinancialRecordResponse(
        Long id,
        BigDecimal amount,
        RecordType type,
        String category,
        LocalDate entryDate,
        String notes,
        Instant createdAt,
        Instant updatedAt
) {
}
