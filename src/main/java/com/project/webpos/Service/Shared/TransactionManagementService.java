package com.project.webpos.Service.Shared;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import com.project.webpos.Entity.TransactionSummary;
import com.project.webpos.Exception.InvalidRequestException;
import com.project.webpos.Record.TenderDetails;
import com.project.webpos.Record.XReportDetails;
import com.project.webpos.Service.TransactionPaymentService;
import com.project.webpos.Service.TransactionSummaryService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class TransactionManagementService {
  private final TransactionPaymentService transactionPaymentService;
  private final TransactionSummaryService transactionSummaryService;
  @Qualifier("applicationTaskExecutor")
  private final Executor taskExecutor;

  /**
   * Generates the necessary information to generate an X-Report.
   * @return an object of {@code XReportDetails} that contains the needed values
   *         during X Report generation/printing.
   * @throws InvalidRequestException thrown if X-Report has already been performed.
   */
  public XReportDetails GenerateXReport() {
    if (transactionSummaryService.isXReportIdExistingToday())
      throw new InvalidRequestException("X_REPORT_ID_EXIST",
          "creation/generation of x report id. exist at transaction summary table",
          "there is an existing x report id today. cannot perform this action");

    if (transactionPaymentService.isXReportIdExistingToday())
      throw new InvalidRequestException("X_REPORT_ID_EXIST",
          "creation/generation of x report id. exist at transaction payment table",
          "there is an existing x report id today. cannot perform this action");

    LocalDate transDateRef = transactionSummaryService.xReportTransDateRefToProcess();

    BigDecimal floatEntry = BigDecimal.ZERO, removeTender = BigDecimal.ZERO;
    BigDecimal grossSales = BigDecimal.ZERO;
    BigDecimal discount = BigDecimal.ZERO;
    BigDecimal totalNetSales = BigDecimal.ZERO;
    BigDecimal vatableSales = BigDecimal.ZERO;
    BigDecimal vatAmount = BigDecimal.ZERO;
    BigDecimal vatExempt = BigDecimal.ZERO;
    BigDecimal zeroRatedSales = BigDecimal.ZERO;
    BigDecimal salesForTheDay = BigDecimal.ZERO;
    String begSi = "", endSi = "";

    CompletableFuture<List<TenderDetails>> tenderDetails = CompletableFuture.supplyAsync(
        () -> transactionPaymentService.getTenderDetailsByTransDateRef(transDateRef),
        taskExecutor);

    CompletableFuture<List<TransactionSummary>> transactionSummaryFuture = CompletableFuture.supplyAsync(
        () -> transactionSummaryService.getTransactionSummaryByTransactionDateRef(transDateRef),
        taskExecutor);

    CompletableFuture<BigDecimal> oldAccumulatedSales = CompletableFuture.supplyAsync(
        () -> transactionSummaryService.getOldAccumulatedSales(),
        taskExecutor);

    CompletableFuture<BigDecimal> newAccumulatedSales = CompletableFuture.supplyAsync(
        () -> transactionSummaryService.getNewAccumulatedSales(),
        taskExecutor);

    CompletableFuture.allOf(tenderDetails, transactionSummaryFuture, oldAccumulatedSales, newAccumulatedSales).join();

    List<TransactionSummary> transactionSummary = transactionSummaryFuture.join();

    for(TransactionSummary summary : transactionSummary) {
      grossSales = grossSales.add(summary.getGrossSales());
      discount = discount.add(summary.getDiscountAmount());
      totalNetSales = totalNetSales.add(summary.getNetSales());
      vatAmount = vatAmount.add(summary.getVatAmount());
    }

    if(transactionSummary.size() != 0){
        begSi = transactionSummary.getFirst().getTransactionNo();
        endSi = transactionSummary.getLast().getTransactionNo();
        salesForTheDay = newAccumulatedSales.join().subtract(oldAccumulatedSales.join());
        transactionPaymentService.writeXReportId(transDateRef);
        transactionSummaryService.writeXRepotId(transDateRef);
    }
    
    return new XReportDetails(
        tenderDetails.join(),
        transDateRef,
        floatEntry,
        removeTender,
        grossSales,
        discount,
        totalNetSales,
        vatableSales,
        vatAmount,
        vatExempt,
        zeroRatedSales,
        begSi,
        endSi,
        oldAccumulatedSales.join(),
        newAccumulatedSales.join(),
        salesForTheDay
    );
  }
}
