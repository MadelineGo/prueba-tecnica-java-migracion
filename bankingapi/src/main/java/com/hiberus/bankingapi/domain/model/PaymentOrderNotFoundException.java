package com.hiberus.bankingapi.domain.model;

public class PaymentOrderNotFoundException extends RuntimeException {

  private final String paymentOrderId;

  public PaymentOrderNotFoundException(String paymentOrderId) {
    super("Payment order with id '" + paymentOrderId + "' was not found");
    this.paymentOrderId = paymentOrderId;
  }

  public String getPaymentOrderId() {
    return paymentOrderId;
  }
}

