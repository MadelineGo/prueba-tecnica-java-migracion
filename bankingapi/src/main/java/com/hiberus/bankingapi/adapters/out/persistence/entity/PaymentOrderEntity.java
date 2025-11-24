package com.hiberus.bankingapi.adapters.out.persistence.entity;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.Transient;
import org.springframework.data.domain.Persistable;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;

@Data
@Table("payment_orders")
public class PaymentOrderEntity implements Persistable<String> {

  @Id
  private String id;

  @Transient
  private boolean isNew = false;

  @Column("external_reference")
  private String externalReference;

  @Column("debtor_iban")
  private String debtorIban;

  @Column("creditor_iban")
  private String creditorIban;

  @Column("amount")
  private BigDecimal amount;

  @Column("currency")
  private String currency;

  @Column("remittance_information")
  private String remittanceInformation;

  @Column("requested_execution_date")
  private LocalDate requestedExecutionDate;

  @Column("status")
  private String status;

  @Column("creation_date_time")
  private OffsetDateTime creationDateTime;

  @Column("last_update_date_time")
  private OffsetDateTime lastUpdateDateTime;

  @Override
  public boolean isNew() {
    return isNew;
  }
}
