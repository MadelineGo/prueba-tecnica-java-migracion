package com.hiberus.bankingapi.adapters.in;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.reactive.AutoConfigureWebTestClient;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.reactive.server.WebTestClient;

import com.hiberus.bankingapi.model.AccountReferenceDto;
import com.hiberus.bankingapi.model.AmountDto;
import com.hiberus.bankingapi.model.PaymentOrderCreateRequestDto;
import com.hiberus.bankingapi.model.PaymentOrderCreateResponseDto;
import com.hiberus.bankingapi.model.PaymentOrderDto;
import com.hiberus.bankingapi.model.PaymentOrderStatusDto;

import org.testcontainers.containers.PostgreSQLContainer;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureWebTestClient
class PaymentInitiationControllerIntegrationTest {

    private static final PostgreSQLContainer<?> POSTGRES = new PostgreSQLContainer<>("postgres:16-alpine")
            .withDatabaseName("paymentdb")
            .withUsername("postgres")
            .withPassword("password");

    static {
        POSTGRES.start();
    }

    @DynamicPropertySource
    static void configureProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.r2dbc.url", () -> String.format("r2dbc:postgresql://%s:%d/%s",
                POSTGRES.getHost(),
                POSTGRES.getMappedPort(PostgreSQLContainer.POSTGRESQL_PORT),
                POSTGRES.getDatabaseName()));
        registry.add("spring.r2dbc.username", POSTGRES::getUsername);
        registry.add("spring.r2dbc.password", POSTGRES::getPassword);

        registry.add("spring.flyway.url", POSTGRES::getJdbcUrl);
        registry.add("spring.flyway.user", POSTGRES::getUsername);
        registry.add("spring.flyway.password", POSTGRES::getPassword);
    }

    @Autowired
    private WebTestClient webTestClient;

    @Test
    void initiatePaymentOrder_shouldCreatePaymentOrder() {
        PaymentOrderCreateResponseDto response = createPaymentOrder();

        assertThat(response).isNotNull();
        assertThat(response.getPaymentOrderId()).isNotBlank();
        assertThat(response.getPaymentOrderStatus()).isEqualTo("created");
    }

    @Test
    void retrievePaymentOrder_shouldReturnCreatedPaymentOrder() {
        PaymentOrderCreateResponseDto created = createPaymentOrder();

        PaymentOrderDto dto = webTestClient.get()
                .uri("/payment-initiation/payment-orders/{id}", created.getPaymentOrderId())
                .exchange()
                .expectStatus().isOk()
                .expectBody(PaymentOrderDto.class)
                .returnResult()
                .getResponseBody();

        assertThat(dto).isNotNull();
        assertThat(dto.getPaymentOrderId()).isEqualTo(created.getPaymentOrderId());
        assertThat(dto.getExternalReference()).startsWith("EXT-");
        assertThat(dto.getInstructedAmount()).isNotNull();
        assertThat(dto.getInstructedAmount().getAmount()).isEqualByComparingTo("100.50");
        assertThat(dto.getInstructedAmount().getCurrency()).isEqualTo("EUR");
    }

    @Test
    void retrievePaymentOrderStatus_shouldReturnCreatedStatus() {
        PaymentOrderCreateResponseDto created = createPaymentOrder();

        PaymentOrderStatusDto statusDto = webTestClient.get()
                .uri("/payment-initiation/payment-orders/{id}/status", created.getPaymentOrderId())
                .exchange()
                .expectStatus().isOk()
                .expectBody(PaymentOrderStatusDto.class)
                .returnResult()
                .getResponseBody();

        assertThat(statusDto).isNotNull();
        assertThat(statusDto.getPaymentOrderId()).isEqualTo(created.getPaymentOrderId());
        assertThat(statusDto.getPaymentOrderStatus()).isEqualTo("CREATED");
        assertThat(statusDto.getStatusUpdatedAt()).isNotNull();
    }

    private PaymentOrderCreateResponseDto createPaymentOrder() {
        PaymentOrderCreateRequestDto request = new PaymentOrderCreateRequestDto();
        request.setExternalReference("EXT-" + UUID.randomUUID());

        AccountReferenceDto debtor = new AccountReferenceDto();
        debtor.setIban("DE1234567890");
        request.setDebtorAccount(debtor);

        AccountReferenceDto creditor = new AccountReferenceDto();
        creditor.setIban("DE0987654321");
        request.setCreditorAccount(creditor);

        AmountDto amount = new AmountDto();
        amount.setAmount(BigDecimal.valueOf(100.50));
        amount.setCurrency("EUR");
        request.setInstructedAmount(amount);

        request.setRemittanceInformation("integration test");
        request.setRequestedExecutionDate(LocalDate.now().plusDays(1));

        return webTestClient.post()
                .uri("/payment-initiation/payment-orders")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(request)
                .exchange()
                .expectStatus().isCreated()
                .expectBody(PaymentOrderCreateResponseDto.class)
                .returnResult()
                .getResponseBody();
    }
}
