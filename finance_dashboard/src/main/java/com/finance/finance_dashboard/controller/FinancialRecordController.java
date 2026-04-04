package com.finance.finance_dashboard.controller;

import com.finance.finance_dashboard.model.dto.ApiResponse;
import com.finance.finance_dashboard.model.dto.FinancialRecordDto;
import com.finance.finance_dashboard.service.FinancialRecordService;
import com.finance.finance_dashboard.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.UUID;

@RestController
@RequestMapping("/records")
@Tag(name = "Financial Records", description = "Financial record management endpoints")
@SecurityRequirement(name = "Bearer Authentication")
@Slf4j
public class FinancialRecordController {

    @Autowired
    private FinancialRecordService recordService;

    @Autowired
    private UserService userService;

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Create financial record", description = "Create a new financial record (ADMIN only)")
    public ResponseEntity<ApiResponse<FinancialRecordDto>> createRecord(
            @AuthenticationPrincipal String currentUserEmail,
            @Valid @RequestBody FinancialRecordDto recordDto) {
        log.info("Creating financial record for email: {}", currentUserEmail);
        UUID currentUserId = userService.getUserByEmail(currentUserEmail).getId();
        FinancialRecordDto createdRecord = recordService.createRecord(recordDto, currentUserId);
        return ResponseEntity.status(HttpStatus.CREATED).body(new ApiResponse<>(true, "Record created successfully", createdRecord));
    }

    @GetMapping
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Get all financial records", description = "Get paginated list of financial records with optional filters")
    public ResponseEntity<ApiResponse<Page<FinancialRecordDto>>> getAllRecords(
            @RequestParam(required = false) String type,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            @RequestParam(required = false) String search,
            Pageable pageable) {
        log.info("Fetching financial records with filters - type: {}, category: {}", type, category);

        Page<FinancialRecordDto> records;

        if (search != null && !search.isBlank()) {
            records = recordService.searchRecords(search, pageable);
        } else if (type != null && !type.isBlank()) {
            records = recordService.getRecordsByType(type, pageable);
        } else if (category != null && !category.isBlank()) {
            records = recordService.getRecordsByCategory(category, pageable);
        } else if (startDate != null && endDate != null) {
            records = recordService.getRecordsByDateRange(startDate, endDate, pageable);
        } else {
            records = recordService.getAllRecords(pageable);
        }

        return ResponseEntity.ok(new ApiResponse<>(true, "Records retrieved successfully", records));
    }

    @GetMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Get record by ID", description = "Retrieve a financial record by its ID")
    public ResponseEntity<ApiResponse<FinancialRecordDto>> getRecordById(@PathVariable UUID id) {
        log.info("Fetching record with id: {}", id);
        FinancialRecordDto recordDto = recordService.getRecordById(id);
        return ResponseEntity.ok(new ApiResponse<>(true, "Record retrieved successfully", recordDto));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Update financial record", description = "Update a financial record (ADMIN only)")
    public ResponseEntity<ApiResponse<FinancialRecordDto>> updateRecord(
            @PathVariable UUID id,
            @Valid @RequestBody FinancialRecordDto updateDto) {
        log.info("Updating record with id: {}", id);
        FinancialRecordDto updatedRecord = recordService.updateRecord(id, updateDto);
        return ResponseEntity.ok(new ApiResponse<>(true, "Record updated successfully", updatedRecord));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Delete financial record", description = "Soft delete a financial record (ADMIN only)")
    public ResponseEntity<ApiResponse<Void>> deleteRecord(@PathVariable UUID id) {
        log.info("Deleting record with id: {}", id);
        recordService.deleteRecord(id);
        return ResponseEntity.ok(new ApiResponse<>(true, "Record deleted successfully"));
    }
}
