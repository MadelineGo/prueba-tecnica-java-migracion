package com.hiberus.bankingapi.adapters.in;

import com.hiberus.bankingapi.adapters.in.mapper.PaymentOrderApiMapper;
import com.hiberus.bankingapi.api.PaymentInitiationApi;
import com.hiberus.bankingapi.model.PaymentOrderCreateRequestDto;
import com.hiberus.bankingapi.model.PaymentOrderCreateResponseDto;
import com.hiberus.bankingapi.model.PaymentOrderDto;
import com.hiberus.bankingapi.model.PaymentOrderStatusDto;
import com.hiberus.bankingapi.ports.in.CreatePaymentOrderPort;
import com.hiberus.bankingapi.ports.in.GetPaymentOrderPort;
import com.hiberus.bankingapi.ports.in.GetPaymentOrderStatusPort;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

// Adaptador controlador WebFlux para Payment Initiation
@RestController
public class PaymentInitiationController implements PaymentInitiationApi {

  private final CreatePaymentOrderPort createPaymentOrderPort;
  private final GetPaymentOrderStatusPort getPaymentOrderStatusPort;
  private final GetPaymentOrderPort getPaymentOrderPort;
  private final PaymentOrderApiMapper mapper;

  public PaymentInitiationController(
      CreatePaymentOrderPort createPaymentOrderPort,
      GetPaymentOrderStatusPort getPaymentOrderStatusPort,
      GetPaymentOrderPort getPaymentOrderPort,
      PaymentOrderApiMapper mapper) {
    this.mapper = mapper;
    this.createPaymentOrderPort = createPaymentOrderPort;
    this.getPaymentOrderStatusPort = getPaymentOrderStatusPort;
    this.getPaymentOrderPort = getPaymentOrderPort;
  }

  @Override
  public Mono<ResponseEntity<PaymentOrderCreateResponseDto>> initiatePaymentOrder(
      @Valid Mono<PaymentOrderCreateRequestDto> paymentOrderCreateRequest,
      ServerWebExchange exchange) {

    return paymentOrderCreateRequest
        .map(mapper::toCommand)
        .flatMap(createPaymentOrderPort::createPaymentOrder)
        .map(response -> ResponseEntity.status(HttpStatus.CREATED).body(response));
  }

  @Override
  public Mono<ResponseEntity<PaymentOrderDto>> retrievePaymentOrder(
      String paymentOrderId, ServerWebExchange exchange) {

    return getPaymentOrderPort
        .getPaymentOrder(paymentOrderId)
        .map(response -> ResponseEntity.status(HttpStatus.OK).body(response))
        .defaultIfEmpty(ResponseEntity.notFound().build());
  }

  @Override
  public Mono<ResponseEntity<PaymentOrderStatusDto>> retrievePaymentOrderStatus(
      String paymentOrderId, ServerWebExchange exchange) {

    return getPaymentOrderStatusPort
        .getPaymentOrderStatus(paymentOrderId)
        .map(response -> ResponseEntity.status(HttpStatus.OK).body(response))
        .defaultIfEmpty(ResponseEntity.notFound().build());
  }
}
