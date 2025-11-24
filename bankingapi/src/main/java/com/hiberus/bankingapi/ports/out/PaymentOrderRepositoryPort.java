package com.hiberus.bankingapi.ports.out;

import reactor.core.publisher.Mono;
import com.hiberus.bankingapi.domain.model.PaymentOrder;

// Puerto de salida para persistencia de PaymentOrder
public interface PaymentOrderRepositoryPort {

    Mono<PaymentOrder> save(PaymentOrder paymentOrder);

    Mono<PaymentOrder> findById(String id);

}
