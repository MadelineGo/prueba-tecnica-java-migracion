package com.hiberus.bankingapi.adapters.in.mapper;

import com.hiberus.bankingapi.application.command.CreatePaymentOrderCommand;
import com.hiberus.bankingapi.domain.model.PaymentOrder;
import com.hiberus.bankingapi.model.AccountReferenceDto;
import com.hiberus.bankingapi.model.AmountDto;
import com.hiberus.bankingapi.model.PaymentOrderCreateRequestDto;
import com.hiberus.bankingapi.model.PaymentOrderCreateResponseDto;
import com.hiberus.bankingapi.model.PaymentOrderDto;
import com.hiberus.bankingapi.model.PaymentOrderStatusDto;
import java.util.Locale;
import org.springframework.stereotype.Component;

@Component
public class PaymentOrderApiMapper {

  // Mapea PaymentOrderCreateRequest a CreatePaymentOrderCommand
  public CreatePaymentOrderCommand toCommand(PaymentOrderCreateRequestDto request) {
    return new CreatePaymentOrderCommand(
        request.getExternalReference(),
        request.getDebtorAccount().getIban(),
        request.getCreditorAccount().getIban(),
        request.getInstructedAmount().getAmount(),
        request.getInstructedAmount().getCurrency(),
        request.getRemittanceInformation(),
        request.getRequestedExecutionDate());
  }

  // Mapea PaymentOrder a PaymentOrderCreateResponse
  public PaymentOrderCreateResponseDto toCreateResponseDto(PaymentOrder order) {
    PaymentOrderCreateResponseDto response = new PaymentOrderCreateResponseDto();
    response.setPaymentOrderId(order.getId());
    response.setPaymentOrderStatus(order.getStatus().name().toLowerCase(Locale.ROOT));
    return response;
  }

  // Mapea PaymentOrder a PaymentOrderStatus
  public PaymentOrderStatusDto toPaymentOrderStatusDto(PaymentOrder order) {
    PaymentOrderStatusDto dto = new PaymentOrderStatusDto();
    dto.setPaymentOrderId(order.getId());
    dto.setPaymentOrderStatus(order.getStatus().name());
    dto.setStatusUpdatedAt(order.getLastUpdateDateTime());
    return dto;
  }

  // Mapea PaymentOrder a PaymentOrderDto
  public PaymentOrderDto toPaymentOrderDto(PaymentOrder request) {
    PaymentOrderDto paymentOrder = new PaymentOrderDto();
    paymentOrder.setPaymentOrderId(request.getId());
    paymentOrder.setExternalReference(request.getExternalReference());
    paymentOrder.setDebtorAccount(new AccountReferenceDto(request.getDebtorAccount().getIban()));
    paymentOrder.setCreditorAccount(new AccountReferenceDto(request.getCreditorAccount().getIban()));
    paymentOrder.setInstructedAmount(
        new AmountDto(
            request.getInstructedAmount().getAmount(),
            request.getInstructedAmount().getCurrency()));
    paymentOrder.setRemittanceInformation(request.getRemittanceInformation());
    paymentOrder.setRequestedExecutionDate(request.getRequestedExecutionDate());
    paymentOrder.setPaymentOrderStatus(request.getStatus().name());
    paymentOrder.statusUpdatedAt(request.getLastUpdateDateTime());
    return paymentOrder;
  }
}
