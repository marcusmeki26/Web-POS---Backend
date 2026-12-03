package com.project.webpos.Repository;

import java.time.LocalDate;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.project.webpos.Entity.TransactionPayment;
import com.project.webpos.Record.TenderDetails;

public interface TransactionPaymentRepository extends JpaRepository<TransactionPayment, Integer>, JpaSpecificationExecutor<TransactionPayment> {
  List<TransactionPayment> findAllByTransactionDateRef(LocalDate transDate);

  @Query("""
    SELECT new com.project.webpos.Record.TenderDetails(tp.description, SUM(tp.amountTendered), COUNT(*))
    FROM TransactionPayment tp
    WHERE tp.transactionDateRef = :transDate
    GROUP BY tp.description
    """)
  List<TenderDetails> findTenderDetailSummary(@Param("transDate") LocalDate transDate);

  @Query("""
    SELECT tp.xReportId
    FROM TransactionPayment tp
    WHERE tp.transactionDateRef = :#{T(java.time.LocalDate).now()}
    LIMIT 1
    """)
  String checkXReportIdToday();
  
  @Query("""
      SELECT tp.xReportId
      FROM TransactionPayment tp
      WHERE tp.xReportId <> ''
      ORDER BY tp.receiptNo DESC
      LIMIT 1
    """)
String getLastXReportId();
}
