package com.project.webpos.Record;

import java.math.BigDecimal;

import com.project.webpos.Enum.TenderFunction;

public record TenderTypeRespone(
  Integer code,
  String tenderDescription,
  BigDecimal maxTenderAmount,
  TenderFunction tenderFunction
){
}
