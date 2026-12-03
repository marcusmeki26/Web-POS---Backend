package com.project.webpos.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import org.springframework.beans.BeanWrapperImpl;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import com.project.webpos.Component.DynamicSpecification;
import com.project.webpos.Component.UtilityComponent;
import com.project.webpos.Entity.OrderList;
import com.project.webpos.Entity.TransactionPayment;
import com.project.webpos.Entity.UserPrincipal;
import com.project.webpos.Entity.DTO.PagedResponse;
import com.project.webpos.Entity.DTO.SearchRequest;
import com.project.webpos.Entity.DTO.TransactionPaymentResponse;
import com.project.webpos.Mapper.TransactionPaymentMapper;
import com.project.webpos.Record.TenderDetails;
import com.project.webpos.Repository.TransactionPaymentRepository;

import lombok.RequiredArgsConstructor;

@Service 
@RequiredArgsConstructor 
public class TransactionPaymentService {
  private static final String[] OMIT_FIELDS = {"class", "id"}; 

  private final TransactionPaymentRepository transactionPaymentRepository;
  private final TransactionPaymentMapper transactionPaymentMapper;
  private final UtilityComponent utilityComponent;

  /**
   * Retrieves the transaction payment
   * @param pageable contains the value of {@code Pageable} which specfies the structure of the {@code Page} query
   * @return an object of {@code PageResponse<TransactionPaymentResponse>}
   */
  public PagedResponse<TransactionPaymentResponse> getTransactionPayment(Pageable pageable){
    return new PagedResponse<>(transactionPaymentMapper.toResponseContent(transactionPaymentRepository.findAll(pageable)));
  }

  /**
   * Retrieves the fields from {@code TransactionPayment} entity and humanizes the field names
   * @return a {@code List<String>} that is in humanized form
   */
  @Cacheable(value = "transaction-payment:fields")
  public List<String> getEntityFields(){
    BeanWrapperImpl wrapper = new BeanWrapperImpl(TransactionPayment.class);
    return Stream.of(wrapper.getPropertyDescriptors())
        .map(descriptor -> {
          int indexOfCapitalizedLetter = utilityComponent.getTheIndexOfTheFirstCapitalizedLetter(descriptor.getName());
          
          return utilityComponent.humanizeFieldNames(indexOfCapitalizedLetter, descriptor.getName());
        })
        .filter(field -> !List.of(OMIT_FIELDS).contains(field.toLowerCase()))
        .collect(Collectors.toList());
  }

  /**
   * Retrieves the record based on the filter sent by the user
   * @param searchRequest an object of {@code List<FilterRequest>} that contains the dynamic filter to be used
   * @param pageable contains the value of {@code Pageable} which specfies the structure of the {@code Page} query
   * @return an object of {@code PageResponse<TransactionPaymentResponse>}
   */
  public PagedResponse<TransactionPaymentResponse> getTransactionPaymentSearch(SearchRequest searchRequest, Pageable pageable){
    Specification<TransactionPayment> spec = new DynamicSpecification<>(searchRequest.filters());
    return new PagedResponse<>(transactionPaymentMapper.toResponseContent(transactionPaymentRepository.findAll(spec, pageable)));
  }

  /**
   * Inserts entry type = PAYMENT into Transaction Payment table
   * @param orders contains the {@code List<OrderList>} in which the entry type = PAYMENT
   */
  public void setTransactionPayment(List<OrderList> orders, UserPrincipal userPrincipal){
    Deque<Integer> paymentTender = new ArrayDeque<>();
    List<OrderList> sortedOrders = orders.stream()
        .sorted()
        .toList();
    TransactionPayment paymentLine = new TransactionPayment();
    for(OrderList order: sortedOrders){
      if(
        paymentTender.isEmpty() ||
        paymentTender.peek() != order.getNumber().intValue() || 
        order.getAmount().signum() < 0
      ){
        if(
          paymentTender.size() > 0 &&
          (paymentTender.peek() != order.getNumber().intValue() ||
          order.getAmount().signum() < 0)
        ){
          transactionPaymentRepository.save(paymentLine);
          paymentLine = new TransactionPayment();
        }

        paymentLine.setReceiptNo(order.getReceiptNo());
        paymentLine.setNumber(order.getNumber().intValue());
        paymentLine.setAmountTendered(order.getAmount());
        if(paymentLine.getAmountTendered().compareTo(BigDecimal.valueOf(0)) == -1)
          paymentLine.setChangeLine(true);
        else
          paymentLine.setChangeLine(false);
        paymentLine.setTable(order.getTable());
        paymentLine.setCashierId(userPrincipal.getId());
        paymentLine.setDescription(order.getShortFoodDesc());

        paymentTender.push(order.getNumber().intValue());
      }else{
        BigDecimal newAmount = paymentLine.getAmountTendered().add(order.getAmount());
        paymentLine.setAmountTendered(newAmount);
      }

      if(order.equals(sortedOrders.getLast()))
        transactionPaymentRepository.save(paymentLine);
    }
  }

  /**
   * Checks if there is an existing x-report ID with the date today.
   * @return true if there is an existing x-report ID. Otherwise false if there is none.
   */
  public boolean isXReportIdExistingToday(){
    String xReportId = transactionPaymentRepository.checkXReportIdToday();

    if(xReportId == null || xReportId.isBlank())
      return false;

    return true;
  }

  /**
   * Retrieves a {@code List<TransactionPayment>} based on the given transaction date.
   * @return an object of {@code List<TenderDetails>}
   */
  public List<TenderDetails> getTenderDetailsByTransDateRef(LocalDate transDateRef){
    return transactionPaymentRepository.findTenderDetailSummary(transDateRef);
  }

  /**
   * Writes the X-Report ID based on the given transaction date
   * @param dateToWriteXReportId a value of {@code LocalDate} where the X-Report ID will be written
   */
  public void writeXReportId(LocalDate dateToWriteXReportId){
    String newXReportId = "";
    String xReportId = transactionPaymentRepository.getLastXReportId();

    if(xReportId == null || xReportId.isBlank())
      newXReportId = "0000000001";
    else{
      int incXReportId = Integer.parseInt(xReportId) + 1;
      newXReportId = String.format("%0" + xReportId.length() + "d", incXReportId);
    }

    List<TransactionPayment> transactionPayments = transactionPaymentRepository.findAllByTransactionDateRef(dateToWriteXReportId);
    for(TransactionPayment payment : transactionPayments){
      payment.setXReportId(newXReportId);
    }

    transactionPaymentRepository.saveAll(transactionPayments);
  }
}
