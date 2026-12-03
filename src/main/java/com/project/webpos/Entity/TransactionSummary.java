package com.project.webpos.Entity;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
// import jakarta.persistence.SequenceGenerator;
import lombok.Getter;
import lombok.Setter;

@Entity
@Getter
@Setter
public class TransactionSummary {
  @Id 
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Integer id;

  // Receipt No should appear at the UI
  @Column(nullable = false)
  private String receiptNo;

  // We should increment this manually before insertion
  @Column(nullable = false)
  private String transactionNo;

  @CreationTimestamp
  @Column(nullable = false, updatable = false)
  private LocalDateTime transactionDateTime;

  @CreationTimestamp
  @Column(nullable = false, updatable = false)
  private LocalDate transactionDateRef;

  @Column(precision = 10, scale = 2, nullable = false)
  private BigDecimal grossSales;

  @Column(precision = 10, scale = 2, nullable = false)
  private BigDecimal netSales;
  
  @Column(precision = 10, scale = 2, nullable = false)
  private BigDecimal vatAmount;

  @Column(precision = 10, scale = 2, nullable = false)
  private BigDecimal discountAmount;

  @Column(precision = 10, scale = 2, nullable = false)
  private BigDecimal payment;
  
  @Column(nullable = false)
  private Integer quantity;

  private String xReportId;

  private String zReportId;

  @Column(nullable = false)
  private Integer cashierId;
  
  @CreationTimestamp
  @Column(nullable = false, columnDefinition = "TIMESTAMP DEFAULT CURRENT_TIMESTAMP")
  private LocalDateTime createdAt;

  @UpdateTimestamp 
  @Column(nullable = false, columnDefinition = "TIMESTAMP DEFAULT CURRENT_TIMESTAMP")
  private LocalDateTime updatedAt;
}
