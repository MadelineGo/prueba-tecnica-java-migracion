package com.hiberus.bankingapi.adapters.out.mapper;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;

import org.junit.jupiter.api.Test;

import com.hiberus.bankingapi.adapters.out.persistence.entity.PaymentOrderEntity;
import com.hiberus.bankingapi.domain.model.AccountReference;
import com.hiberus.bankingapi.domain.model.Amount;
import com.hiberus.bankingapi.domain.model.PaymentOrder;
import com.hiberus.bankingapi.domain.model.PaymentOrderStatusEnum;

class PaymentOrderEntityMapperTest {

    private final PaymentOrderEntityMapper mapper = new PaymentOrderEntityMapper();

    @Test
    void toEntity_shouldMapAllFields() {
        OffsetDateTime now = OffsetDateTime.now();
        PaymentOrder order = PaymentOrder.rehydrate(
                "PO-0001",
                "ext-ref",
                AccountReference.of("DE123"),
                AccountReference.of("DE456"),
                Amount.of(BigDecimal.TEN, "EUR"),
                "remittance",
                LocalDate.now(),
                PaymentOrderStatusEnum.CREATED,
                now,
                now);

        PaymentOrderEntity entity = mapper.toEntity(order);

        assertThat(entity.getId()).isEqualTo("PO-0001");
        assertThat(entity.getExternalReference()).isEqualTo("ext-ref");
        assertThat(entity.getDebtorIban()).isEqualTo("DE123");
        assertThat(entity.getCreditorIban()).isEqualTo("DE456");
        assertThat(entity.getAmount()).isEqualTo(BigDecimal.TEN);
        assertThat(entity.getCurrency()).isEqualTo("EUR");
        assertThat(entity.getRemittanceInformation()).isEqualTo("remittance");
        assertThat(entity.getRequestedExecutionDate()).isEqualTo(order.getRequestedExecutionDate());
        assertThat(entity.getStatus()).isEqualTo(PaymentOrderStatusEnum.CREATED.name());
        assertThat(entity.getCreationDateTime()).isEqualTo(now);
        assertThat(entity.getLastUpdateDateTime()).isEqualTo(now);
    }

    @Test
    void toDomain_shouldMapAllFields() {
        OffsetDateTime now = OffsetDateTime.now();
        PaymentOrderEntity entity = new PaymentOrderEntity();
        entity.setId("PO-0001");
        entity.setExternalReference("ext-ref");
        entity.setDebtorIban("DE123");
        entity.setCreditorIban("DE456");
        entity.setAmount(BigDecimal.TEN);
        entity.setCurrency("EUR");
        entity.setRemittanceInformation("remittance");
        entity.setRequestedExecutionDate(LocalDate.now());
        entity.setStatus(PaymentOrderStatusEnum.CREATED.name());
        entity.setCreationDateTime(now);
        entity.setLastUpdateDateTime(now);

        PaymentOrder order = mapper.toDomain(entity);

        assertThat(order.getId()).isEqualTo("PO-0001");
        assertThat(order.getExternalReference()).isEqualTo("ext-ref");
        assertThat(order.getDebtorAccount().getIban()).isEqualTo("DE123");
        assertThat(order.getCreditorAccount().getIban()).isEqualTo("DE456");
        assertThat(order.getInstructedAmount().getAmount()).isEqualTo(BigDecimal.TEN);
        assertThat(order.getInstructedAmount().getCurrency()).isEqualTo("EUR");
        assertThat(order.getRemittanceInformation()).isEqualTo("remittance");
        assertThat(order.getRequestedExecutionDate()).isEqualTo(entity.getRequestedExecutionDate());
        assertThat(order.getStatus()).isEqualTo(PaymentOrderStatusEnum.CREATED);
        assertThat(order.getCreationDateTime()).isEqualTo(now);
        assertThat(order.getLastUpdateDateTime()).isEqualTo(now);
    }
}
