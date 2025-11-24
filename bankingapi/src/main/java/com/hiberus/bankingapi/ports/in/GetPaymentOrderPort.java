package com.hiberus.bankingapi.ports.in;

import com.hiberus.bankingapi.model.PaymentOrderDto;
import reactor.core.publisher.Mono;

public interface GetPaymentOrderPort {

  Mono<PaymentOrderDto> getPaymentOrder(String id);
}
