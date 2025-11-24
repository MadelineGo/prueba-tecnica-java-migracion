package com.hiberus.bankingapi.ports.out;

import static org.assertj.core.api.Assertions.assertThat;

import java.lang.reflect.Method;

import org.junit.jupiter.api.Test;

class PaymentOrderRepositoryPortTest {

    @Test
    void repositoryPortShouldDefineExpectedMethods() throws Exception {
        Method saveMethod = PaymentOrderRepositoryPort.class.getMethod("save",
                com.hiberus.bankingapi.domain.model.PaymentOrder.class);
        Method findByIdMethod = PaymentOrderRepositoryPort.class.getMethod("findById", String.class);

        assertThat(saveMethod).isNotNull();
        assertThat(findByIdMethod).isNotNull();
    }
}

