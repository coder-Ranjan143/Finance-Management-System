package com.ranjan.fms.dto;

import com.ranjan.fms.model.RecordType;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDate;

public record UpdateFinancialRecordRequest(
        @NotNull @DecimalMin(value = "0.01") BigDecimal amount,
        @NotNull RecordType type,
        @NotBlank @Size(max = 100) String category,
        @NotNull LocalDate entryDate,
        @Size(max = 500) String notes
) {
}
