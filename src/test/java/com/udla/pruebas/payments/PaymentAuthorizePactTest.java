package com.udla.pruebas.payments;

import au.com.dius.pact.consumer.MockServer;
import au.com.dius.pact.consumer.dsl.PactDslJsonBody;
import au.com.dius.pact.consumer.dsl.PactDslWithProvider;
import au.com.dius.pact.consumer.junit5.PactConsumerTestExt;
import au.com.dius.pact.consumer.junit5.PactTestFor;
import au.com.dius.pact.core.model.PactSpecVersion;
import au.com.dius.pact.core.model.RequestResponsePact;
import au.com.dius.pact.core.model.annotations.Pact;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import java.math.BigDecimal;
import java.time.Duration;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Ejercicio C: contrato Pact (consumer-driven) para POST /payments/authorize.
 * Al ejecutar se genera target/pacts/commission-app-payments-provider.json
 */
@ExtendWith(PactConsumerTestExt.class)
@PactTestFor(providerName = "payments-provider", pactVersion = PactSpecVersion.V3)
class PaymentAuthorizePactTest {

    private static final Map<String, String> JSON = Map.of("Content-Type", "application/json");

    @Pact(consumer = "commission-app")
    RequestResponsePact authorizeApproved(PactDslWithProvider builder) {
        PactDslJsonBody request = new PactDslJsonBody()
                .stringType("cardToken", "tok_123")
                .decimalType("amount", 25.50)
                .stringValue("currency", "USD")
                .stringType("merchantId", "m-1");
        PactDslJsonBody response = new PactDslJsonBody()
                .stringType("authorizationId", "auth-1")
                .stringValue("status", "APPROVED");
        return builder
                .given("la tarjeta tok_123 tiene fondos")
                .uponReceiving("una solicitud de autorizacion valida")
                .path("/payments/authorize")
                .method("POST")
                .headers(JSON)
                .body(request)
                .willRespondWith()
                .status(200)
                .headers(JSON)
                .body(response)
                .toPact();
    }

    @Test
    @PactTestFor(pactMethod = "authorizeApproved")
    void consumidorCumpleElContrato(MockServer mockServer) {
        PaymentClient client = new PaymentClient(mockServer.getUrl(), Duration.ofSeconds(3));

        AuthorizeResponse r = client.authorize(
                new AuthorizeRequest("tok_123", new BigDecimal("25.50"), "USD", "m-1"));

        assertThat(r.status()).isEqualTo("APPROVED");
        assertThat(r.authorizationId()).isNotBlank();
    }
}
