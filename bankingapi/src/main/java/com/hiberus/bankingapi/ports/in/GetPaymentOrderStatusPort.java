package com.hiberus.bankingapi.ports.in;

import com.hiberus.bankingapi.model.PaymentOrderStatusDto;
import reactor.core.publisher.Mono;

// Puerto de entrada para obtener estado de PaymentOrder
public interface GetPaymentOrderStatusPort {

  Mono<PaymentOrderStatusDto> getPaymentOrderStatus(String id);
}
