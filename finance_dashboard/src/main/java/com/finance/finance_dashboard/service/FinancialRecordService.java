package com.finance.finance_dashboard.service;


import com.finance.finance_dashboard.exception.ResourceNotFoundException;
import com.finance.finance_dashboard.model.dto.FinancialRecordDto;
import com.finance.finance_dashboard.model.entity.FinancialRecord;
import com.finance.finance_dashboard.model.entity.User;
import com.finance.finance_dashboard.repository.FinancialRecordRepository;
import com.finance.finance_dashboard.repository.UserRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.UUID;

@Service
@Slf4j
public class FinancialRecordService {

    @Autowired
    private FinancialRecordRepository recordRepository;

    @Autowired
    private UserRepository userRepository;

    /**
     * Create a new financial record - ADMIN only
     */
    @Transactional
    public FinancialRecordDto createRecord(FinancialRecordDto recordDto, UUID createdByUserId) {
        log.info("Creating new financial record for user: {}", createdByUserId);

        User createdByUser = userRepository.findById(createdByUserId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + createdByUserId));

        FinancialRecord record = FinancialRecord.builder()
                .amount(recordDto.getAmount())
                .type(recordDto.getType())
                .category(recordDto.getCategory())
                .date(recordDto.getDate())
                .description(recordDto.getDescription())
                .createdBy(createdByUser)
                .isDeleted(false)
                .build();

        FinancialRecord savedRecord = recordRepository.save(record);
        log.info("Financial record created successfully with id: {}", savedRecord.getId());

        return mapToFinancialRecordDto(savedRecord);
    }

    /**
     * Get all financial records with pagination
     */
    public Page<FinancialRecordDto> getAllRecords(Pageable pageable) {
        log.debug("Fetching all financial records");
        return recordRepository.findAllActive(pageable)
                .map(this::mapToFinancialRecordDto);
    }

    /**
     * Get financial record by ID
     */
    public FinancialRecordDto getRecordById(UUID recordId) {
        log.debug("Fetching financial record with id: {}", recordId);
        FinancialRecord record = recordRepository.findById(recordId)
                .orElseThrow(() -> new ResourceNotFoundException("Record not found with id: " + recordId));

        if (record.getIsDeleted()) {
            throw new ResourceNotFoundException("Record not found");
        }

        return mapToFinancialRecordDto(record);
    }

    /**
     * Get records by type (INCOME/EXPENSE)
     */
    public Page<FinancialRecordDto> getRecordsByType(String type, Pageable pageable) {
        log.debug("Fetching records by type: {}", type);
        return recordRepository.findByType(com.finance.finance_dashboard.enums.RecordType.valueOf(type), pageable)
                .map(this::mapToFinancialRecordDto);
    }

    /**
     * Get records by category
     */
    public Page<FinancialRecordDto> getRecordsByCategory(String category, Pageable pageable) {
        log.debug("Fetching records by category: {}", category);
        return recordRepository.findByCategory(category, pageable)
                .map(this::mapToFinancialRecordDto);
    }

    /**
     * Get records by date range
     */
    public Page<FinancialRecordDto> getRecordsByDateRange(LocalDate startDate, LocalDate endDate, Pageable pageable) {
        log.debug("Fetching records between {} and {}", startDate, endDate);
        return recordRepository.findByDateRange(startDate, endDate, pageable)
                .map(this::mapToFinancialRecordDto);
    }

    /**
     * Search records by keyword
     */
    public Page<FinancialRecordDto> searchRecords(String keyword, Pageable pageable) {
        log.debug("Searching records with keyword: {}", keyword);
        return recordRepository.searchByKeyword(keyword, pageable)
                .map(this::mapToFinancialRecordDto);
    }

    /**
     * Update financial record - ADMIN only
     */
    @Transactional
    public FinancialRecordDto updateRecord(UUID recordId, FinancialRecordDto updateDto) {
        log.info("Updating financial record with id: {}", recordId);

        FinancialRecord record = recordRepository.findById(recordId)
                .orElseThrow(() -> new ResourceNotFoundException("Record not found with id: " + recordId));

        if (record.getIsDeleted()) {
            throw new ResourceNotFoundException("Record not found");
        }

        if (updateDto.getAmount() != null) {
            record.setAmount(updateDto.getAmount());
        }
        if (updateDto.getType() != null) {
            record.setType(updateDto.getType());
        }
        if (updateDto.getCategory() != null && !updateDto.getCategory().isBlank()) {
            record.setCategory(updateDto.getCategory());
        }
        if (updateDto.getDate() != null) {
            record.setDate(updateDto.getDate());
        }
        if (updateDto.getDescription() != null) {
            record.setDescription(updateDto.getDescription());
        }

        FinancialRecord updatedRecord = recordRepository.save(record);
        log.info("Financial record updated successfully with id: {}", recordId);

        return mapToFinancialRecordDto(updatedRecord);
    }

    /**
     * Soft delete financial record - ADMIN only
     */
    @Transactional
    public void deleteRecord(UUID recordId) {
        log.info("Deleting financial record with id: {}", recordId);

        FinancialRecord record = recordRepository.findById(recordId)
                .orElseThrow(() -> new ResourceNotFoundException("Record not found with id: " + recordId));

        record.setIsDeleted(true);
        recordRepository.save(record);

        log.info("Financial record soft deleted successfully with id: {}", recordId);
    }

    /**
     * Map FinancialRecord entity to FinancialRecordDto
     */
    private FinancialRecordDto mapToFinancialRecordDto(FinancialRecord record) {
        return FinancialRecordDto.builder()
                .id(record.getId())
                .amount(record.getAmount())
                .type(record.getType())
                .category(record.getCategory())
                .date(record.getDate())
                .description(record.getDescription())
                .createdById(record.getCreatedBy().getId())
                .createdByName(record.getCreatedBy().getName())
                .createdAt(record.getCreatedAt())
                .updatedAt(record.getUpdatedAt())
                .build();
    }
}
