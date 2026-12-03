package com.project.webpos.Controller.v1;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.project.webpos.Record.TenderTypeRespone;
import com.project.webpos.Service.TenderTypeService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import lombok.RequiredArgsConstructor;

@RestController 
@RequiredArgsConstructor 
@RequestMapping("/api/v1/tender-type")
public class TenderTypeController {
  private final TenderTypeService tenderTypeService;

  @GetMapping
  @ResponseStatus(HttpStatus.OK)
  @Operation(
    summary = "Retrieves tender types",
    description = "Retrieves all tender type setup"
  )
  @ApiResponse(responseCode = "200", description = "Successfully retrieved tender types")
  public List<TenderTypeRespone> getTenderTypes(){
    return tenderTypeService.getTenderTypes();
  }
}
