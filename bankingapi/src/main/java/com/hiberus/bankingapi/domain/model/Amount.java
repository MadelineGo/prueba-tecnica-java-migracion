package com.hiberus.bankingapi.domain.model;

import java.math.BigDecimal;

public class Amount {
  private final BigDecimal amount;
  private final String currency;

  private Amount(BigDecimal amount, String currency) {
    this.amount = amount;
    this.currency = currency;
  }

  public static Amount of(BigDecimal amount, String currency) {
    if (amount == null || amount.signum() <= 0) {
      throw new IllegalArgumentException("Amount must be positive");
    }
    if (currency == null || currency.isBlank()) {
      throw new IllegalArgumentException("Currency must not be null or empty");
    }
    return new Amount(amount, currency);
  }

  public BigDecimal getAmount() {
    return amount;
  }

  public String getCurrency() {
    return currency;
  }
}
