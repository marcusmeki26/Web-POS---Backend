package com.project.webpos.Repository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.project.webpos.Entity.TransactionSummary;

@Repository
public interface TransactionSummaryRepository extends JpaRepository<TransactionSummary,Long>, JpaSpecificationExecutor<TransactionSummary> {
  List<TransactionSummary> findAllByTransactionDateRef(LocalDate transDate);

  @Query("SELECT ts " + 
         "FROM TransactionSummary ts " +
         "ORDER BY ts.receiptNo DESC " +
         "LIMIT 1")
  TransactionSummary findCurrentReceiptNo();

  @Query ("SELECT ts.transactionNo " +
          "FROM  TransactionSummary ts " + 
          "WHERE ts.transactionNo != '' " +
          "ORDER BY ts.receiptNo DESC " + 
          "LIMIT 1")
  String findLastTransactionNo();
    
  @Query("""
    SELECT SUM(ts.netSales)
    FROM TransactionSummary ts
    """)
  Optional<BigDecimal> sumNetSales();

  @Query("""
    SELECT SUM(ts.netSales)
    FROM TransactionSummary ts
    WHERE ts.transactionDateRef <> :#{T(java.time.LocalDate).now()}
    """)
  Optional<BigDecimal> sumNetSalesExceptToday();

  @Query("""
    SELECT ts.xReportId
    FROM TransactionSummary ts
    WHERE ts.transactionDateRef = :#{T(java.time.LocalDate).now()}
    LIMIT 1
    """)
  String checkXReportIdToday();

  @Query("""
      SELECT ts.xReportId
      FROM TransactionSummary ts
      WHERE ts.xReportId <> ''
      ORDER BY ts.receiptNo DESC
      LIMIT 1
    """)
  String getLastXReportId();

  @Query("""
      SELECT ts.transactionDateRef
      FROM TransactionSummary ts
      WHERE ts.xReportId = ''
      LIMIT 1
    """)
  Optional<LocalDate> getTransDateRefWithoutXReportId();
}
