package com.hiberus.bankingapi.domain.model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.Objects;
import java.util.UUID;

// Modelo de dominio PaymentOrder (agregue atributos y lógica de negocio)
public class PaymentOrder {

  private String id;
  private String externalReference;
  private AccountReference debtorAccount;
  private AccountReference creditorAccount;
  private Amount instructedAmount;
  private String remittanceInformation;
  private LocalDate requestedExecutionDate;
  private PaymentOrderStatusEnum status;
  private OffsetDateTime creationDateTime;
  private OffsetDateTime lastUpdateDateTime;

  private PaymentOrder(
      String id,
      String externalReference,
      AccountReference debtorAccount,
      AccountReference creditorAccount,
      Amount instructedAmount,
      String remittanceInformation,
      LocalDate requestedExecutionDate,
      PaymentOrderStatusEnum status,
      OffsetDateTime creationDateTime,
      OffsetDateTime lastUpdateDateTime) {

    this.id = id;
    this.externalReference = Objects.requireNonNull(externalReference);
    this.debtorAccount = Objects.requireNonNull(debtorAccount);
    this.creditorAccount = Objects.requireNonNull(creditorAccount);
    this.instructedAmount = Objects.requireNonNull(instructedAmount);
    this.remittanceInformation = remittanceInformation;
    this.requestedExecutionDate = Objects.requireNonNull(requestedExecutionDate);
    this.status = status;
    this.creationDateTime = creationDateTime;

    this.lastUpdateDateTime = lastUpdateDateTime;
  }

  public static PaymentOrder initiate(
      String externalReference,
      AccountReference debtorAccount,
      AccountReference creditorAccount,
      BigDecimal amount,
      String currency,
      String remittanceInformation,
      LocalDate requestedExecutionDate) {

    OffsetDateTime now = OffsetDateTime.now();

    return new PaymentOrder(
        null,
        externalReference,
        debtorAccount,
        creditorAccount,
        Amount.of(amount, currency),
        remittanceInformation,
        requestedExecutionDate,
        PaymentOrderStatusEnum.CREATED,
        now,
        now);
  }

  public static PaymentOrder rehydrate(
      String id,
      String externalReference,
      AccountReference debtorAccount,
      AccountReference creditorAccount,
      Amount instructedAmount,
      String remittanceInformation,
      LocalDate requestedExecutionDate,
      PaymentOrderStatusEnum status,
      OffsetDateTime creationDateTime,
      OffsetDateTime lastUpdateDateTime) {
    return new PaymentOrder(
        id,
        externalReference,
        debtorAccount,
        creditorAccount,
        instructedAmount,
        remittanceInformation,
        requestedExecutionDate,
        status,
        creationDateTime,
        lastUpdateDateTime);
  }

  // Getters

  public String getId() {
    return id;
  }

  public String getExternalReference() {
    return externalReference;
  }

  public AccountReference getDebtorAccount() {
    return debtorAccount;
  }

  public AccountReference getCreditorAccount() {
    return creditorAccount;
  }

  public Amount getInstructedAmount() {

    return instructedAmount;
  }

  public String getRemittanceInformation() {
    return remittanceInformation;
  }

  public LocalDate getRequestedExecutionDate() {
    return requestedExecutionDate;
  }

  public PaymentOrderStatusEnum getStatus() {
    return status;
  }

  public OffsetDateTime getCreationDateTime() {
    return creationDateTime;
  }

  public OffsetDateTime getLastUpdateDateTime() {
    return lastUpdateDateTime;
  }
}
