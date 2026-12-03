package com.project.webpos.Controller.v1;

import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.project.webpos.Record.XReportDetails;
import com.project.webpos.Service.Shared.TransactionManagementService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import lombok.RequiredArgsConstructor;

@RestController 
@RequestMapping("/api/v1/generate-report")
@PreAuthorize("hasRole('OWNER')")
@RequiredArgsConstructor 
public class ReportGenerationController {
  private final TransactionManagementService transactionManagementService;

  @GetMapping("/x-report")
  @ResponseStatus(HttpStatus.OK)
  @PreAuthorize("hasAnyRole('OWNER','MANAGER')")
  @Operation(
    summary = "Handles X Report Information",
    description = "Retrieves all necessary information to generate an X Report"
  )
  @ApiResponses({
    @ApiResponse(responseCode = "200", description = "Successfully retrieved X Report Information"),
    @ApiResponse(responseCode = "400", description = "X Report has already been performed")
  })
  public XReportDetails generateXReport(){
    return transactionManagementService.GenerateXReport();
  }

  @GetMapping("/y-report")
  @ResponseStatus(HttpStatus.OK)
  @PreAuthorize("hasAnyRole('OWNER','MANAGER')")
  public void generateYReport(){
    
  }

  @GetMapping("/z-report")
  @ResponseStatus(HttpStatus.OK)
  @PreAuthorize("hasAnyRole('OWNER','MANAGER')")
  public void generateZReport(){
    
  }
}
