package com.ranjan.fms.service;

import com.ranjan.fms.dto.CreateFinancialRecordRequest;
import com.ranjan.fms.dto.FinancialRecordResponse;
import com.ranjan.fms.dto.UpdateFinancialRecordRequest;
import com.ranjan.fms.exception.BadRequestException;
import com.ranjan.fms.exception.NotFoundException;
import com.ranjan.fms.model.FinancialRecord;
import com.ranjan.fms.model.RecordType;
import com.ranjan.fms.repository.FinancialRecordRepository;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Service
@Transactional
public class FinancialRecordService {

    private final FinancialRecordRepository financialRecordRepository;

    public FinancialRecordService(FinancialRecordRepository financialRecordRepository) {
        this.financialRecordRepository = financialRecordRepository;
    }

    public List<FinancialRecordResponse> getRecords(RecordType type, String category, LocalDate from, LocalDate to) {
        validateDateRange(from, to);
        Specification<FinancialRecord> specification = Specification.allOf(
                FinancialRecordSpecifications.hasType(type),
                FinancialRecordSpecifications.hasCategory(category),
                FinancialRecordSpecifications.dateFrom(from),
                FinancialRecordSpecifications.dateTo(to)
        );
        return financialRecordRepository.findAll(specification).stream()
                .sorted((left, right) -> right.getEntryDate().compareTo(left.getEntryDate()))
                .map(this::toResponse)
                .toList();
    }

    public FinancialRecordResponse getRecord(Long id) {
        return toResponse(getRecordEntity(id));
    }

    public FinancialRecordResponse createRecord(CreateFinancialRecordRequest request) {
        FinancialRecord record = new FinancialRecord();
        applyRecordChanges(record, request.amount(), request.type(), request.category(), request.entryDate(), request.notes());
        return toResponse(financialRecordRepository.save(record));
    }

    public FinancialRecordResponse updateRecord(Long id, UpdateFinancialRecordRequest request) {
        FinancialRecord record = getRecordEntity(id);
        applyRecordChanges(record, request.amount(), request.type(), request.category(), request.entryDate(), request.notes());
        return toResponse(record);
    }

    public void deleteRecord(Long id) {
        financialRecordRepository.delete(getRecordEntity(id));
    }

    public List<FinancialRecord> getAllRecordEntities() {
        return financialRecordRepository.findAll();
    }

    public FinancialRecordResponse toResponse(FinancialRecord record) {
        return new FinancialRecordResponse(
                record.getId(),
                record.getAmount(),
                record.getType(),
                record.getCategory(),
                record.getEntryDate(),
                record.getNotes(),
                record.getCreatedAt(),
                record.getUpdatedAt()
        );
    }

    private void validateDateRange(LocalDate from, LocalDate to) {
        if (from != null && to != null && from.isAfter(to)) {
            throw new BadRequestException("from date must be before or equal to to date");
        }
    }

    private FinancialRecord getRecordEntity(Long id) {
        return financialRecordRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Financial record not found: " + id));
    }

    private void applyRecordChanges(FinancialRecord record, BigDecimal amount, RecordType type,
                                    String category, LocalDate entryDate, String notes) {
        record.setAmount(amount);
        record.setType(type);
        record.setCategory(category.trim());
        record.setEntryDate(entryDate);
        record.setNotes(notes == null || notes.isBlank() ? null : notes.trim());
    }
}
