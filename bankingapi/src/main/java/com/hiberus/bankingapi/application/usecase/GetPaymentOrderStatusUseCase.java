package com.hiberus.bankingapi.application.usecase;

import com.hiberus.bankingapi.adapters.in.mapper.PaymentOrderApiMapper;
import com.hiberus.bankingapi.model.PaymentOrderStatusDto;
import com.hiberus.bankingapi.ports.in.GetPaymentOrderStatusPort;
import com.hiberus.bankingapi.ports.out.PaymentOrderRepositoryPort;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

// Caso de uso para obtener el estado de una orden de pago
@Service
public class GetPaymentOrderStatusUseCase implements GetPaymentOrderStatusPort {

  private final PaymentOrderRepositoryPort repository;
  private final PaymentOrderApiMapper mapper;

  public GetPaymentOrderStatusUseCase(
      PaymentOrderRepositoryPort repository, PaymentOrderApiMapper mapper) {
    this.repository = repository;
    this.mapper = mapper;
  }

  @Override
  public Mono<PaymentOrderStatusDto> getPaymentOrderStatus(String id) {
    return repository.findById(id).map(mapper::toPaymentOrderStatusDto);
  }
}
