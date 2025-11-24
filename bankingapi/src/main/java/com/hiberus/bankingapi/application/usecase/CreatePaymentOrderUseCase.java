package com.hiberus.bankingapi.application.usecase;

import com.hiberus.bankingapi.adapters.in.mapper.PaymentOrderApiMapper;
import com.hiberus.bankingapi.application.command.CreatePaymentOrderCommand;
import com.hiberus.bankingapi.domain.model.AccountReference;
import com.hiberus.bankingapi.domain.model.PaymentOrder;
import com.hiberus.bankingapi.model.PaymentOrderCreateResponseDto;
import com.hiberus.bankingapi.ports.in.CreatePaymentOrderPort;
import com.hiberus.bankingapi.ports.out.PaymentOrderRepositoryPort;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

// Caso de uso para crear una orden de pago
@Service
public class CreatePaymentOrderUseCase implements CreatePaymentOrderPort {

  private final PaymentOrderRepositoryPort repository;
  private final PaymentOrderApiMapper mapper;

  public CreatePaymentOrderUseCase(
      PaymentOrderRepositoryPort repository, PaymentOrderApiMapper mapper) {
    this.repository = repository;
    this.mapper = mapper;
  }

  @Override
  public Mono<PaymentOrderCreateResponseDto> createPaymentOrder(
      CreatePaymentOrderCommand command) {

    PaymentOrder paymentOrder =
        PaymentOrder.initiate(
            command.externalReference(),
            AccountReference.of(command.debtorAccountIban()),
            AccountReference.of(command.creditorAccountIban()),
            command.amount(),
            command.currency(),
            command.remittanceInformation(),
            command.requestedExecutionDate());

    return repository.save(paymentOrder).map(mapper::toCreateResponseDto);
  }
}
