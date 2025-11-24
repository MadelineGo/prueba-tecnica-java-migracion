package com.hiberus.bankingapi.application.command;

import java.math.BigDecimal;
import java.time.LocalDate;

public record CreatePaymentOrderCommand(
        String externalReference,
        String debtorAccountIban,
        String creditorAccountIban,
        BigDecimal amount,
        String currency,
        String remittanceInformation,
        LocalDate requestedExecutionDate) {
}
