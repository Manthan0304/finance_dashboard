package com.finance.finance_dashboard.service;

import com.finance.finance_dashboard.enums.RecordType;
import com.finance.finance_dashboard.model.dto.DashboardSummaryDto;
import com.finance.finance_dashboard.model.dto.FinancialRecordDto;
import com.finance.finance_dashboard.repository.FinancialRecordRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@Slf4j
public class DashboardService {

    @Autowired
    private FinancialRecordRepository recordRepository;

    @Autowired
    private FinancialRecordService financialRecordService;

    /**
     * Get dashboard summary with totals
     */
    public DashboardSummaryDto getDashboardSummary() {
        log.debug("Fetching dashboard summary");

        BigDecimal totalIncome = recordRepository.getTotalByType(RecordType.INCOME);
        BigDecimal totalExpense = recordRepository.getTotalByType(RecordType.EXPENSE);

        totalIncome = totalIncome != null ? totalIncome : BigDecimal.ZERO;
        totalExpense = totalExpense != null ? totalExpense : BigDecimal.ZERO;

        BigDecimal netBalance = totalIncome.subtract(totalExpense);

        Map<String, BigDecimal> categoryWiseTotals = getCategoryWiseTotals();
        Long totalRecords = recordRepository.countActiveRecords();

        return DashboardSummaryDto.builder()
                .totalIncome(totalIncome)
                .totalExpense(totalExpense)
                .netBalance(netBalance)
                .totalRecords(totalRecords != null ? totalRecords : 0L)
                .categoryWiseTotals(categoryWiseTotals)
                .build();
    }

    /**
     * Get category-wise totals
     */
    private Map<String, BigDecimal> getCategoryWiseTotals() {
        log.debug("Fetching category-wise totals");

        Map<String, BigDecimal> categoryTotals = new HashMap<>();
        List<Object[]> results = recordRepository.getCategoryWiseTotals();

        for (Object[] row : results) {
            String category = (String) row[0];
            BigDecimal total = (BigDecimal) row[1];
            categoryTotals.put(category, total);
        }

        return categoryTotals;
    }

    /**
     * Get recent financial records
     */
    public List<FinancialRecordDto> getRecentActivity() {
        log.debug("Fetching recent activity");
        return recordRepository.findRecentRecords()
                .stream()
                .map(record -> FinancialRecordDto.builder()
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
                        .build())
                .toList();
    }
}
