package com.ranjan.fms.service;

import com.ranjan.fms.dto.CategoryTotalResponse;
import com.ranjan.fms.dto.DashboardSummaryResponse;
import com.ranjan.fms.dto.FinancialRecordResponse;
import com.ranjan.fms.dto.TrendPointResponse;
import com.ranjan.fms.model.FinancialRecord;
import com.ranjan.fms.model.RecordType;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.YearMonth;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@Transactional(readOnly = true)
public class DashboardService {

    private final FinancialRecordService financialRecordService;

    public DashboardService(FinancialRecordService financialRecordService) {
        this.financialRecordService = financialRecordService;
    }

    public DashboardSummaryResponse getSummary() {
        List<FinancialRecord> records = financialRecordService.getAllRecordEntities();

        BigDecimal totalIncome = sumByType(records, RecordType.INCOME);
        BigDecimal totalExpenses = sumByType(records, RecordType.EXPENSE);
        BigDecimal netBalance = totalIncome.subtract(totalExpenses);

        List<CategoryTotalResponse> categoryTotals = records.stream()
                .collect(Collectors.groupingBy(
                        record -> record.getType() + "::" + record.getCategory(),
                        Collectors.reducing(BigDecimal.ZERO, FinancialRecord::getAmount, BigDecimal::add)
                ))
                .entrySet().stream()
                .map(entry -> {
                    String[] parts = entry.getKey().split("::", 2);
                    return new CategoryTotalResponse(parts[1], RecordType.valueOf(parts[0]), entry.getValue());
                })
                .sorted(Comparator.comparing(CategoryTotalResponse::type).thenComparing(CategoryTotalResponse::category))
                .toList();

        List<FinancialRecordResponse> recentActivity = records.stream()
                .sorted(Comparator.comparing(FinancialRecord::getEntryDate).reversed())
                .limit(5)
                .map(financialRecordService::toResponse)
                .toList();

        Map<YearMonth, List<FinancialRecord>> recordsByMonth = new LinkedHashMap<>();
        records.stream()
                .sorted(Comparator.comparing(FinancialRecord::getEntryDate))
                .forEach(record -> recordsByMonth.computeIfAbsent(YearMonth.from(record.getEntryDate()), key -> new java.util.ArrayList<>()).add(record));

        List<TrendPointResponse> monthlyTrends = recordsByMonth.entrySet().stream()
                .map(entry -> {
                    BigDecimal income = sumByType(entry.getValue(), RecordType.INCOME);
                    BigDecimal expenses = sumByType(entry.getValue(), RecordType.EXPENSE);
                    return new TrendPointResponse(entry.getKey(), income, expenses, income.subtract(expenses));
                })
                .toList();

        return new DashboardSummaryResponse(totalIncome, totalExpenses, netBalance, categoryTotals, recentActivity, monthlyTrends);
    }

    private BigDecimal sumByType(List<FinancialRecord> records, RecordType recordType) {
        return records.stream()
                .filter(record -> record.getType() == recordType)
                .map(FinancialRecord::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}
