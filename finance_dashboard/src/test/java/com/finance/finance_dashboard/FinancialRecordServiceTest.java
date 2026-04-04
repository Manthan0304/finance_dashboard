package com.finance.finance_dashboard;


import com.finance.finance_dashboard.enums.RecordType;
import com.finance.finance_dashboard.enums.UserRole;
import com.finance.finance_dashboard.enums.UserStatus;
import com.finance.finance_dashboard.exception.ResourceNotFoundException;
import com.finance.finance_dashboard.model.dto.FinancialRecordDto;
import com.finance.finance_dashboard.model.entity.FinancialRecord;
import com.finance.finance_dashboard.model.entity.User;
import com.finance.finance_dashboard.repository.FinancialRecordRepository;
import com.finance.finance_dashboard.repository.UserRepository;
import com.finance.finance_dashboard.service.FinancialRecordService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

public class FinancialRecordServiceTest {

    @Mock
    private FinancialRecordRepository recordRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private FinancialRecordService recordService;

    private FinancialRecord testRecord;
    private FinancialRecordDto recordDto;
    private User testUser;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);

        UUID userId = UUID.randomUUID();
        testUser = User.builder()
                .id(userId)
                .name("Test User")
                .email("test@example.com")
                .password("encodedPassword")
                .role(UserRole.ADMIN)
                .status(UserStatus.ACTIVE)
                .isDeleted(false)
                .build();

        UUID recordId = UUID.randomUUID();
        testRecord = FinancialRecord.builder()
                .id(recordId)
                .amount(new BigDecimal("100.00"))
                .type(RecordType.INCOME)
                .category("Salary")
                .date(LocalDate.now())
                .description("Monthly salary")
                .createdBy(testUser)
                .isDeleted(false)
                .build();

        recordDto = FinancialRecordDto.builder()
                .amount(new BigDecimal("100.00"))
                .type(RecordType.INCOME)
                .category("Salary")
                .date(LocalDate.now())
                .description("Monthly salary")
                .build();
    }

    @Test
    void testCreateRecordSuccess() {
        when(userRepository.findById(testUser.getId())).thenReturn(Optional.of(testUser));
        when(recordRepository.save(any(FinancialRecord.class))).thenReturn(testRecord);

        FinancialRecordDto result = recordService.createRecord(recordDto, testUser.getId());

        assertNotNull(result);
        assertEquals(RecordType.INCOME, result.getType());
        assertEquals("Salary", result.getCategory());
        verify(recordRepository, times(1)).save(any(FinancialRecord.class));
    }

    @Test
    void testCreateRecordUserNotFound() {
        UUID userId = UUID.randomUUID();
        when(userRepository.findById(userId)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> recordService.createRecord(recordDto, userId));
    }

    @Test
    void testGetRecordByIdSuccess() {
        when(recordRepository.findById(testRecord.getId())).thenReturn(Optional.of(testRecord));

        FinancialRecordDto result = recordService.getRecordById(testRecord.getId());

        assertNotNull(result);
        assertEquals(RecordType.INCOME, result.getType());
        assertEquals("Salary", result.getCategory());
    }

    @Test
    void testGetRecordByIdNotFound() {
        UUID recordId = UUID.randomUUID();
        when(recordRepository.findById(recordId)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> recordService.getRecordById(recordId));
    }

    @Test
    void testDeleteRecordSuccess() {
        when(recordRepository.findById(testRecord.getId())).thenReturn(Optional.of(testRecord));
        when(recordRepository.save(any(FinancialRecord.class))).thenReturn(testRecord);

        recordService.deleteRecord(testRecord.getId());

        verify(recordRepository, times(1)).save(any(FinancialRecord.class));
        assertTrue(testRecord.getIsDeleted());
    }
}
