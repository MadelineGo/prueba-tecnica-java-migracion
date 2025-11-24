package com.hiberus.bankingapi.domain.model;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import java.time.LocalDate;

import org.junit.jupiter.api.Test;

class PaymentOrderTest {

    @Test
    void initiate_shouldCreatePaymentOrderWithCreatedStatus() {
        PaymentOrder order = PaymentOrder.initiate(
                "ext-ref",
                AccountReference.of("DE1234567890"),
                AccountReference.of("DE0987654321"),
                BigDecimal.TEN,
                "EUR",
                "remittance",
                LocalDate.now());

        assertThat(order.getId()).isNull();
        assertThat(order.getStatus()).isEqualTo(PaymentOrderStatusEnum.CREATED);
        assertThat(order.getCreationDateTime()).isNotNull();
        assertThat(order.getLastUpdateDateTime()).isNotNull();
        assertThat(order.getDebtorAccount().getIban()).isEqualTo("DE1234567890");
        assertThat(order.getCreditorAccount().getIban()).isEqualTo("DE0987654321");
    }
}

