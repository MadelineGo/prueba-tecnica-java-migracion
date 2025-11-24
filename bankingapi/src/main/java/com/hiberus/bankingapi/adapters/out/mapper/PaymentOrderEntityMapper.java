package com.hiberus.bankingapi.adapters.out.mapper;

import com.hiberus.bankingapi.adapters.out.persistence.entity.PaymentOrderEntity;
import com.hiberus.bankingapi.domain.model.AccountReference;
import com.hiberus.bankingapi.domain.model.Amount;
import com.hiberus.bankingapi.domain.model.PaymentOrder;
import com.hiberus.bankingapi.domain.model.PaymentOrderStatusEnum;
import org.springframework.stereotype.Component;

@Component
public class PaymentOrderEntityMapper {

  public PaymentOrderEntity toEntity(PaymentOrder order) {
    PaymentOrderEntity entity = new PaymentOrderEntity();
    entity.setId(order.getId());
    entity.setExternalReference(order.getExternalReference());
    entity.setDebtorIban(order.getDebtorAccount().getIban());
    entity.setCreditorIban(order.getCreditorAccount().getIban());
    entity.setAmount(order.getInstructedAmount().getAmount());
    entity.setCurrency(order.getInstructedAmount().getCurrency());
    entity.setRemittanceInformation(order.getRemittanceInformation());
    entity.setRequestedExecutionDate(order.getRequestedExecutionDate());
    entity.setStatus(order.getStatus().name());
    entity.setCreationDateTime(order.getCreationDateTime());
    entity.setLastUpdateDateTime(order.getLastUpdateDateTime());
    return entity;
  }

  public PaymentOrder toDomain(PaymentOrderEntity entity) {
    PaymentOrder order =
        PaymentOrder.rehydrate(
            entity.getId(),
            entity.getExternalReference(),
            AccountReference.of(entity.getDebtorIban()),
            AccountReference.of(entity.getCreditorIban()),
            Amount.of(entity.getAmount(), entity.getCurrency()),
            entity.getRemittanceInformation(),
            entity.getRequestedExecutionDate(),
            PaymentOrderStatusEnum.valueOf(entity.getStatus()),
            entity.getCreationDateTime(),
            entity.getLastUpdateDateTime());
    return order;
  }
}
