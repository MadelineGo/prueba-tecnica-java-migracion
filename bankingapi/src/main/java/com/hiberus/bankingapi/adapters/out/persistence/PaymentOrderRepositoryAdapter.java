package com.hiberus.bankingapi.adapters.out.persistence;

import com.hiberus.bankingapi.adapters.out.mapper.PaymentOrderEntityMapper;
import com.hiberus.bankingapi.adapters.out.persistence.entity.PaymentOrderEntity;
import com.hiberus.bankingapi.domain.model.PaymentOrderNotFoundException;
import com.hiberus.bankingapi.domain.model.PaymentOrder;
import com.hiberus.bankingapi.ports.out.PaymentOrderRepositoryPort;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

// Adaptador de persistencia R2DBC para PaymentOrder
@Component
public class PaymentOrderRepositoryAdapter implements PaymentOrderRepositoryPort {

  private final SpringDataPaymentOrderRepository repository;
  private final PaymentOrderEntityMapper mapper;

  public PaymentOrderRepositoryAdapter(
      SpringDataPaymentOrderRepository repository, PaymentOrderEntityMapper mapper) {
    this.repository = repository;
    this.mapper = mapper;
  }

  @Override
  public Mono<PaymentOrder> save(PaymentOrder paymentOrder) {
    boolean isNew = paymentOrder.getId() == null;
    Mono<String> idMono =
        isNew
            ? repository
                .getNextSequence()
                .map(seq -> String.format("PO-%04d", seq))
            : Mono.just(paymentOrder.getId());

    return idMono
        .map(
            id -> {
              PaymentOrderEntity entity = mapper.toEntity(paymentOrder);

              entity.setId(id);

              if (isNew) {
                entity.setNew(true);
              }

              return entity;
            })
        .flatMap(repository::save)
        .map(mapper::toDomain);
  }

  @Override
  public Mono<PaymentOrder> findById(String id) {
    return repository
        .findById(id)
        .map(mapper::toDomain)
        .switchIfEmpty(Mono.error(new PaymentOrderNotFoundException(id)));
  }
}
