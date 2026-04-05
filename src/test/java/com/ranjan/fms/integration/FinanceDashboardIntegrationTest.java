package com.ranjan.fms.integration;

import com.ranjan.fms.dto.CreateFinancialRecordRequest;
import com.ranjan.fms.dto.CreateUserRequest;
import com.ranjan.fms.model.FinancialRecord;
import com.ranjan.fms.model.RecordType;
import com.ranjan.fms.model.Role;
import com.ranjan.fms.model.UserAccount;
import com.ranjan.fms.model.UserStatus;
import com.ranjan.fms.repository.FinancialRecordRepository;
import com.ranjan.fms.repository.UserAccountRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
class FinanceDashboardIntegrationTest {

    private MockMvc mockMvc;

    @Autowired
    private UserAccountRepository userAccountRepository;

    @Autowired
    private FinancialRecordRepository financialRecordRepository;

    @Autowired
    private WebApplicationContext webApplicationContext;

    private UserAccount admin;
    private UserAccount analyst;
    private UserAccount viewer;
    private UserAccount inactive;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.webAppContextSetup(webApplicationContext).build();
        financialRecordRepository.deleteAll();
        userAccountRepository.deleteAll();

        admin = userAccountRepository.save(user("Admin", "admin@test.local", Role.ADMIN, UserStatus.ACTIVE));
        analyst = userAccountRepository.save(user("Analyst", "analyst@test.local", Role.ANALYST, UserStatus.ACTIVE));
        viewer = userAccountRepository.save(user("Viewer", "viewer@test.local", Role.VIEWER, UserStatus.ACTIVE));
        inactive = userAccountRepository.save(user("Inactive", "inactive@test.local", Role.VIEWER, UserStatus.INACTIVE));

        financialRecordRepository.save(record(new BigDecimal("5000.00"), RecordType.INCOME, "Salary", LocalDate.of(2026, 3, 1), "March salary"));
        financialRecordRepository.save(record(new BigDecimal("600.00"), RecordType.INCOME, "Freelance", LocalDate.of(2026, 3, 15), "Design sprint"));
        financialRecordRepository.save(record(new BigDecimal("1200.00"), RecordType.EXPENSE, "Rent", LocalDate.of(2026, 3, 2), "Monthly rent"));
        financialRecordRepository.save(record(new BigDecimal("250.00"), RecordType.EXPENSE, "Food", LocalDate.of(2026, 3, 18), "Groceries"));
    }

    @Test
    void adminCanCreateUsers() throws Exception {
        CreateUserRequest request = new CreateUserRequest("New Admin", "new-admin@test.local", Role.ADMIN, UserStatus.ACTIVE);

        mockMvc.perform(post("/api/users")
                        .header("X-User-Id", admin.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "%s",
                                  "email": "%s",
                                  "role": "%s",
                                  "status": "%s"
                                }
                                """.formatted(request.name(), request.email(), request.role(), request.status())))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.email").value("new-admin@test.local"))
                .andExpect(jsonPath("$.role").value("ADMIN"));
    }

    @Test
    void viewerCannotCreateRecords() throws Exception {
        CreateFinancialRecordRequest request = new CreateFinancialRecordRequest(
                new BigDecimal("100.00"),
                RecordType.EXPENSE,
                "Travel",
                LocalDate.of(2026, 3, 25),
                "Cab fare"
        );

        mockMvc.perform(post("/api/records")
                        .header("X-User-Id", viewer.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "amount": %s,
                                  "type": "%s",
                                  "category": "%s",
                                  "entryDate": "%s",
                                  "notes": "%s"
                                }
                                """.formatted(request.amount(), request.type(), request.category(), request.entryDate(), request.notes())))
                .andExpect(status().isForbidden());
    }

    @Test
    void analystCanReadDashboardSummary() throws Exception {
        mockMvc.perform(get("/api/dashboard/summary")
                        .header("X-User-Id", analyst.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalIncome").value(5600.00))
                .andExpect(jsonPath("$.totalExpenses").value(1450.00))
                .andExpect(jsonPath("$.netBalance").value(4150.00))
                .andExpect(jsonPath("$.recentActivity.length()").value(4));
    }

    @Test
    void invalidDateRangeReturnsBadRequest() throws Exception {
        mockMvc.perform(get("/api/records")
                        .header("X-User-Id", analyst.getId())
                        .param("from", "2026-03-20")
                        .param("to", "2026-03-01"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value("from date must be before or equal to to date"));
    }

    @Test
    void inactiveUsersAreBlocked() throws Exception {
        mockMvc.perform(get("/api/dashboard/summary")
                        .header("X-User-Id", inactive.getId()))
                .andExpect(status().isForbidden());
    }

    private UserAccount user(String name, String email, Role role, UserStatus status) {
        UserAccount user = new UserAccount();
        user.setName(name);
        user.setEmail(email);
        user.setRole(role);
        user.setStatus(status);
        return user;
    }

    private FinancialRecord record(BigDecimal amount, RecordType type, String category, LocalDate date, String notes) {
        FinancialRecord record = new FinancialRecord();
        record.setAmount(amount);
        record.setType(type);
        record.setCategory(category);
        record.setEntryDate(date);
        record.setNotes(notes);
        return record;
    }
}
