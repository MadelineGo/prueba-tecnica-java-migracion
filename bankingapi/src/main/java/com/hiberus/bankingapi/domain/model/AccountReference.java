package com.hiberus.bankingapi.domain.model;

public class AccountReference {

  private final String iban;

  private AccountReference(String iban) {
    this.iban = iban;
  }

  public static AccountReference of(String iban) {
    if (iban == null || iban.isBlank()) {
      throw new IllegalArgumentException("IBAN must not be null or empty");
    }
    return new AccountReference(iban);
  }

  public String getIban() {
    return iban;
  }
}
