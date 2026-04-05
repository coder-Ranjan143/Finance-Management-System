package com.ranjan.fms.controller;

import com.ranjan.fms.dto.CreateFinancialRecordRequest;
import com.ranjan.fms.dto.FinancialRecordResponse;
import com.ranjan.fms.dto.UpdateFinancialRecordRequest;
import com.ranjan.fms.model.RecordType;
import com.ranjan.fms.model.Role;
import com.ranjan.fms.security.RequireRoles;
import com.ranjan.fms.service.FinancialRecordService;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/records")
public class FinancialRecordController {

    private final FinancialRecordService financialRecordService;

    public FinancialRecordController(FinancialRecordService financialRecordService) {
        this.financialRecordService = financialRecordService;
    }

    @GetMapping
    @RequireRoles({Role.VIEWER, Role.ANALYST, Role.ADMIN})
    public List<FinancialRecordResponse> getRecords(
            @RequestParam(required = false) RecordType type,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to
    ) {
        return financialRecordService.getRecords(type, category, from, to);
    }

    @GetMapping("/{id}")
    @RequireRoles({Role.VIEWER, Role.ANALYST, Role.ADMIN})
    public FinancialRecordResponse getRecord(@PathVariable Long id) {
        return financialRecordService.getRecord(id);
    }

    @PostMapping
    @RequireRoles(Role.ADMIN)
    @ResponseStatus(HttpStatus.CREATED)
    public FinancialRecordResponse createRecord(@Valid @RequestBody CreateFinancialRecordRequest request) {
        return financialRecordService.createRecord(request);
    }

    @PutMapping("/{id}")
    @RequireRoles(Role.ADMIN)
    public FinancialRecordResponse updateRecord(@PathVariable Long id, @Valid @RequestBody UpdateFinancialRecordRequest request) {
        return financialRecordService.updateRecord(id, request);
    }

    @DeleteMapping("/{id}")
    @RequireRoles(Role.ADMIN)
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteRecord(@PathVariable Long id) {
        financialRecordService.deleteRecord(id);
    }
}
