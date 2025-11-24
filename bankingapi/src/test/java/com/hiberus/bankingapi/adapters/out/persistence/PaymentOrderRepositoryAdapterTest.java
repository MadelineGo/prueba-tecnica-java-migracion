package com.hiberus.bankingapi.adapters.out.persistence;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import com.hiberus.bankingapi.adapters.out.mapper.PaymentOrderEntityMapper;
import com.hiberus.bankingapi.adapters.out.persistence.entity.PaymentOrderEntity;
import com.hiberus.bankingapi.domain.model.AccountReference;
import com.hiberus.bankingapi.domain.model.Amount;
import com.hiberus.bankingapi.domain.model.PaymentOrder;
import com.hiberus.bankingapi.domain.model.PaymentOrderStatusEnum;

import reactor.core.publisher.Mono;

class PaymentOrderRepositoryAdapterTest {

    @Mock
    private SpringDataPaymentOrderRepository repository;

    @Mock
    private PaymentOrderEntityMapper mapper;

    @InjectMocks
    private PaymentOrderRepositoryAdapter adapter;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void save_shouldGenerateIdForNewPaymentOrder() {
        PaymentOrder order = PaymentOrder.initiate(
                "ext-ref",
                AccountReference.of("DE123"),
                AccountReference.of("DE456"),
                BigDecimal.TEN,
                "EUR",
                "remittance",
                LocalDate.now());

        PaymentOrderEntity entity = new PaymentOrderEntity();
        entity.setId("PO-0001");
        entity.setCreationDateTime(OffsetDateTime.now());
        entity.setLastUpdateDateTime(OffsetDateTime.now());

        PaymentOrder mappedDomain = PaymentOrder.rehydrate(
                "PO-0001",
                order.getExternalReference(),
                order.getDebtorAccount(),
                order.getCreditorAccount(),
                Amount.of(order.getInstructedAmount().getAmount(), order.getInstructedAmount().getCurrency()),
                order.getRemittanceInformation(),
                order.getRequestedExecutionDate(),
                PaymentOrderStatusEnum.CREATED,
                entity.getCreationDateTime(),
                entity.getLastUpdateDateTime());

        when(repository.getNextSequence()).thenReturn(Mono.just(1L));
        when(mapper.toEntity(any(PaymentOrder.class))).thenReturn(entity);
        when(repository.save(entity)).thenReturn(Mono.just(entity));
        when(mapper.toDomain(entity)).thenReturn(mappedDomain);

        PaymentOrder result = adapter.save(order).block();

        verify(repository).getNextSequence();
        verify(mapper).toEntity(any(PaymentOrder.class));
        verify(repository).save(entity);
        verify(mapper).toDomain(entity);
        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo("PO-0001");
    }

    @Test
    void findById_shouldReturnMappedDomain() {
        String id = "PO-0001";

        PaymentOrderEntity entity = new PaymentOrderEntity();
        entity.setId(id);

        PaymentOrder mappedDomain = PaymentOrder.rehydrate(
                id,
                "ext-ref",
                AccountReference.of("DE123"),
                AccountReference.of("DE456"),
                Amount.of(BigDecimal.TEN, "EUR"),
                "remittance",
                LocalDate.now(),
                PaymentOrderStatusEnum.CREATED,
                OffsetDateTime.now(),
                OffsetDateTime.now());

        when(repository.findById(id)).thenReturn(Mono.just(entity));
        when(mapper.toDomain(entity)).thenReturn(mappedDomain);

        PaymentOrder result = adapter.findById(id).block();

        verify(repository).findById(id);
        verify(mapper).toDomain(entity);
        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo(id);
    }
}
