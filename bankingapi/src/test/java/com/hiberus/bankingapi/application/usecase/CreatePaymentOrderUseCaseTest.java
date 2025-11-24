package com.hiberus.bankingapi.application.usecase;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.LocalDate;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import com.hiberus.bankingapi.adapters.in.mapper.PaymentOrderApiMapper;
import com.hiberus.bankingapi.application.command.CreatePaymentOrderCommand;
import com.hiberus.bankingapi.domain.model.AccountReference;
import com.hiberus.bankingapi.domain.model.Amount;
import com.hiberus.bankingapi.domain.model.PaymentOrder;
import com.hiberus.bankingapi.domain.model.PaymentOrderStatusEnum;
import com.hiberus.bankingapi.model.PaymentOrderCreateResponseDto;
import com.hiberus.bankingapi.ports.out.PaymentOrderRepositoryPort;

import reactor.core.publisher.Mono;

class CreatePaymentOrderUseCaseTest {

    @Mock
    private PaymentOrderRepositoryPort repository;

    @Mock
    private PaymentOrderApiMapper mapper;

    @InjectMocks
    private CreatePaymentOrderUseCase useCase;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void createPaymentOrder_shouldCallRepositoryAndMapper() {
        CreatePaymentOrderCommand command = new CreatePaymentOrderCommand(
                "ext-ref-1",
                "DE1234567890",
                "DE0987654321",
                BigDecimal.TEN,
                "EUR",
                "test remittance",
                LocalDate.now());

        PaymentOrder paymentOrder = PaymentOrder.rehydrate(
                "PO-0001",
                command.externalReference(),
                AccountReference.of(command.debtorAccountIban()),
                AccountReference.of(command.creditorAccountIban()),
                Amount.of(command.amount(), command.currency()),
                command.remittanceInformation(),
                command.requestedExecutionDate(),
                PaymentOrderStatusEnum.CREATED,
                null,
                null);

        PaymentOrderCreateResponseDto responseDto = new PaymentOrderCreateResponseDto();
        responseDto.setPaymentOrderId("PO-0001");
        responseDto.setPaymentOrderStatus("created");

        when(repository.save(any(PaymentOrder.class))).thenReturn(Mono.just(paymentOrder));
        when(mapper.toCreateResponseDto(paymentOrder)).thenReturn(responseDto);

        Mono<PaymentOrderCreateResponseDto> result = useCase.createPaymentOrder(command);

        PaymentOrderCreateResponseDto resultDto = result.block();

        verify(repository).save(any(PaymentOrder.class));
        verify(mapper).toCreateResponseDto(paymentOrder);
        assertThat(resultDto).isNotNull();
        assertThat(resultDto.getPaymentOrderId()).isEqualTo("PO-0001");
        assertThat(resultDto.getPaymentOrderStatus()).isEqualTo("created");
    }

}
