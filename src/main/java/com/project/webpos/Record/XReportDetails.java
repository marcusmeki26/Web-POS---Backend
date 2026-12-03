package com.project.webpos.Record;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public record XReportDetails(
  List<TenderDetails> tenderDetails,
  LocalDate transactionDate,
  BigDecimal floatEntry,
  BigDecimal removeTender,
  BigDecimal grossSales,
  BigDecimal discount,
  BigDecimal totalNetSales,
  BigDecimal vatableSales,
  BigDecimal vatAmount,
  BigDecimal vatExemptSales,
  BigDecimal zeroRatedSales,
  String beginningSi,
  String endingSi,
  BigDecimal oldAccumulatedSales,
  BigDecimal newAccumulatedSales,
  BigDecimal salesForTheDay
) {
}
