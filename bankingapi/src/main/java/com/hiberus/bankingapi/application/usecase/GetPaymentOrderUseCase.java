package com.hiberus.bankingapi.application.usecase;

import com.hiberus.bankingapi.adapters.in.mapper.PaymentOrderApiMapper;
import com.hiberus.bankingapi.model.PaymentOrderDto;
import com.hiberus.bankingapi.ports.in.GetPaymentOrderPort;
import com.hiberus.bankingapi.ports.out.PaymentOrderRepositoryPort;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

@Service
public class GetPaymentOrderUseCase implements GetPaymentOrderPort {

  private final PaymentOrderRepositoryPort repository;
  private final PaymentOrderApiMapper mapper;

  public GetPaymentOrderUseCase(
      PaymentOrderRepositoryPort repository, PaymentOrderApiMapper mapper) {
    this.repository = repository;
    this.mapper = mapper;
  }

  @Override
  public Mono<PaymentOrderDto> getPaymentOrder(String id) {
    return repository.findById(id).map(mapper::toPaymentOrderDto);
  }
}
