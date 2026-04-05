package com.ranjan.fms.config;

import com.ranjan.fms.model.FinancialRecord;
import com.ranjan.fms.model.RecordType;
import com.ranjan.fms.model.Role;
import com.ranjan.fms.model.UserAccount;
import com.ranjan.fms.model.UserStatus;
import com.ranjan.fms.repository.FinancialRecordRepository;
import com.ranjan.fms.repository.UserAccountRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Configuration
public class DataInitializer {

    @Bean
    CommandLineRunner seedData(UserAccountRepository userAccountRepository,
                               FinancialRecordRepository financialRecordRepository) {
        return args -> {
            if (userAccountRepository.count() == 0) {
                userAccountRepository.saveAll(List.of(
                        buildUser("Admin User", "admin@fms.local", Role.ADMIN, UserStatus.ACTIVE),
                        buildUser("Analyst User", "analyst@fms.local", Role.ANALYST, UserStatus.ACTIVE),
                        buildUser("Viewer User", "viewer@fms.local", Role.VIEWER, UserStatus.ACTIVE),
                        buildUser("Inactive User", "inactive@fms.local", Role.VIEWER, UserStatus.INACTIVE)
                ));
            }

            if (financialRecordRepository.count() == 0) {
                financialRecordRepository.saveAll(List.of(
                        buildRecord(new BigDecimal("4500.00"), RecordType.INCOME, "Salary", LocalDate.now().minusDays(15), "Primary salary"),
                        buildRecord(new BigDecimal("1200.00"), RecordType.INCOME, "Consulting", LocalDate.now().minusDays(8), "Client project"),
                        buildRecord(new BigDecimal("1400.00"), RecordType.EXPENSE, "Housing", LocalDate.now().minusDays(10), "Monthly rent"),
                        buildRecord(new BigDecimal("180.50"), RecordType.EXPENSE, "Food", LocalDate.now().minusDays(3), "Weekly groceries"),
                        buildRecord(new BigDecimal("49.99"), RecordType.EXPENSE, "Software", LocalDate.now().minusDays(1), "Tooling cost")
                ));
            }
        };
    }

    private UserAccount buildUser(String name, String email, Role role, UserStatus status) {
        UserAccount user = new UserAccount();
        user.setName(name);
        user.setEmail(email);
        user.setRole(role);
        user.setStatus(status);
        return user;
    }

    private FinancialRecord buildRecord(BigDecimal amount, RecordType type, String category, LocalDate date, String notes) {
        FinancialRecord record = new FinancialRecord();
        record.setAmount(amount);
        record.setType(type);
        record.setCategory(category);
        record.setEntryDate(date);
        record.setNotes(notes);
        return record;
    }
}
