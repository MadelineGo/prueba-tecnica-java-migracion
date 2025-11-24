package com.hiberus.bankingapi.application.usecase;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.OffsetDateTime;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import com.hiberus.bankingapi.adapters.in.mapper.PaymentOrderApiMapper;
import com.hiberus.bankingapi.domain.model.PaymentOrder;
import com.hiberus.bankingapi.domain.model.PaymentOrderStatusEnum;
import com.hiberus.bankingapi.model.PaymentOrderStatusDto;
import com.hiberus.bankingapi.ports.out.PaymentOrderRepositoryPort;

import reactor.core.publisher.Mono;

class GetPaymentOrderStatusUseCaseTest {

    @Mock
    private PaymentOrderRepositoryPort repository;

    @Mock
    private PaymentOrderApiMapper mapper;

    @InjectMocks
    private GetPaymentOrderStatusUseCase useCase;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void getPaymentOrderStatus_shouldReturnMappedStatus() {
        String id = "PO-0001";

        PaymentOrder paymentOrder = org.mockito.Mockito.mock(PaymentOrder.class);
        PaymentOrderStatusDto statusDto = new PaymentOrderStatusDto();
        statusDto.setPaymentOrderId(id);
        statusDto.setPaymentOrderStatus(PaymentOrderStatusEnum.CREATED.name());
        statusDto.setStatusUpdatedAt(OffsetDateTime.now());

        when(repository.findById(id)).thenReturn(Mono.just(paymentOrder));
        when(mapper.toPaymentOrderStatusDto(paymentOrder)).thenReturn(statusDto);

        Mono<PaymentOrderStatusDto> result = useCase.getPaymentOrderStatus(id);

        PaymentOrderStatusDto resultDto = result.block();

        verify(repository).findById(id);
        verify(mapper).toPaymentOrderStatusDto(paymentOrder);
        assertThat(resultDto).isNotNull();
        assertThat(resultDto.getPaymentOrderId()).isEqualTo(id);
        assertThat(resultDto.getPaymentOrderStatus()).isEqualTo(PaymentOrderStatusEnum.CREATED.name());
    }
}

