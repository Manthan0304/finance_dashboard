package com.finance.finance_dashboard.repository;


import com.finance.finance_dashboard.enums.RecordType;
import com.finance.finance_dashboard.model.entity.FinancialRecord;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Repository
public interface FinancialRecordRepository extends JpaRepository<FinancialRecord, UUID> {

    @Query("SELECT fr FROM FinancialRecord fr WHERE fr.isDeleted = false ORDER BY fr.date DESC")
    Page<FinancialRecord> findAllActive(Pageable pageable);

    @Query("SELECT fr FROM FinancialRecord fr WHERE fr.isDeleted = false AND fr.type = :type ORDER BY fr.date DESC")
    Page<FinancialRecord> findByType(@Param("type") RecordType type, Pageable pageable);

    @Query("SELECT fr FROM FinancialRecord fr WHERE fr.isDeleted = false AND fr.category = :category ORDER BY fr.date DESC")
    Page<FinancialRecord> findByCategory(@Param("category") String category, Pageable pageable);

    @Query("SELECT fr FROM FinancialRecord fr WHERE fr.isDeleted = false AND fr.date BETWEEN :startDate AND :endDate ORDER BY fr.date DESC")
    Page<FinancialRecord> findByDateRange(@Param("startDate") LocalDate startDate, @Param("endDate") LocalDate endDate, Pageable pageable);

    @Query("SELECT fr FROM FinancialRecord fr WHERE fr.isDeleted = false AND (LOWER(fr.description) LIKE LOWER(CONCAT('%', :keyword, '%')) OR LOWER(fr.category) LIKE LOWER(CONCAT('%', :keyword, '%'))) ORDER BY fr.date DESC")
    Page<FinancialRecord> searchByKeyword(@Param("keyword") String keyword, Pageable pageable);

    @Query("SELECT SUM(fr.amount) FROM FinancialRecord fr WHERE fr.isDeleted = false AND fr.type = :type")
    BigDecimal getTotalByType(@Param("type") RecordType type);

    @Query("SELECT fr.category, SUM(fr.amount) FROM FinancialRecord fr WHERE fr.isDeleted = false GROUP BY fr.category")
    List<Object[]> getCategoryWiseTotals();

    @Query("SELECT COUNT(fr) FROM FinancialRecord fr WHERE fr.isDeleted = false")
    Long countActiveRecords();

    @Query("SELECT fr FROM FinancialRecord fr WHERE fr.isDeleted = false ORDER BY fr.createdAt DESC LIMIT 10")
    List<FinancialRecord> findRecentRecords();
}
