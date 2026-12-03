package com.project.webpos.Record;

import java.math.BigDecimal;

public record TenderDetails(
  String description,
  BigDecimal amount,
  Long count
) {
}
