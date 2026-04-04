package com.finance.finance_dashboard.controller;

import com.finance.finance_dashboard.model.dto.ApiResponse;
import com.finance.finance_dashboard.model.dto.DashboardSummaryDto;
import com.finance.finance_dashboard.model.dto.FinancialRecordDto;
import com.finance.finance_dashboard.service.DashboardService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/dashboard")
@Tag(name = "Dashboard", description = "Dashboard analytics endpoints")
@SecurityRequirement(name = "Bearer Authentication")
@Slf4j
public class DashboardController {

    @Autowired
    private DashboardService dashboardService;

    @GetMapping("/summary")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Get dashboard summary", description = "Get financial summary including totals and aggregates")
    public ResponseEntity<ApiResponse<DashboardSummaryDto>> getDashboardSummary() {
        log.info("Fetching dashboard summary");
        DashboardSummaryDto summary = dashboardService.getDashboardSummary();
        return ResponseEntity.ok(new ApiResponse<>(true, "Dashboard summary retrieved successfully", summary));
    }

    @GetMapping("/recent-activity")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Get recent activity", description = "Get the 10 most recent financial records")
    public ResponseEntity<ApiResponse<List<FinancialRecordDto>>> getRecentActivity() {
        log.info("Fetching recent activity");
        List<FinancialRecordDto> recentRecords = dashboardService.getRecentActivity();
        return ResponseEntity.ok(new ApiResponse<>(true, "Recent activity retrieved successfully", recentRecords));
    }
}
