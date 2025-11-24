package com.hiberus.bankingapi.ports.in;

import com.hiberus.bankingapi.application.command.CreatePaymentOrderCommand;
import com.hiberus.bankingapi.model.PaymentOrderCreateResponseDto;
import reactor.core.publisher.Mono;

// Puerto de entrada para crear PaymentOrder
public interface CreatePaymentOrderPort {

  Mono<PaymentOrderCreateResponseDto> createPaymentOrder(CreatePaymentOrderCommand command);
}
