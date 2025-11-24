package com.hiberus.bankingapi.adapters.out.persistence;

import com.hiberus.bankingapi.adapters.out.persistence.entity.PaymentOrderEntity;
import org.springframework.data.r2dbc.repository.Query;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Mono;

@Repository
public interface SpringDataPaymentOrderRepository
    extends ReactiveCrudRepository<PaymentOrderEntity, String> {

  @Query("SELECT nextval('payment_order_seq')")
  Mono<Long> getNextSequence();
}
