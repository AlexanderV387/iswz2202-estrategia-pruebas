package com.udla.pruebas.payments;

import com.github.tomakehurst.wiremock.junit5.WireMockExtension;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.RegisterExtension;

import java.math.BigDecimal;
import java.time.Duration;

import static com.github.tomakehurst.wiremock.client.WireMock.*;
import static com.github.tomakehurst.wiremock.core.WireMockConfiguration.options;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/** Ejercicio C: WireMock simula al proveedor, incluidos los escenarios de error. */
class PaymentClientWireMockTest {

    @RegisterExtension
    static WireMockExtension wm = WireMockExtension.newInstance()
            .options(options().dynamicPort()).build();

    private final AuthorizeRequest req =
            new AuthorizeRequest("tok_123", new BigDecimal("25.50"), "USD", "m-1");

    private PaymentClient client(Duration timeout) {
        return new PaymentClient(wm.baseUrl(), timeout);
    }

    @Test
    @DisplayName("Aprobado: 200 con status APPROVED")
    void aprobado() {
        wm.stubFor(post("/payments/authorize")
                .withHeader("Content-Type", containing("application/json"))
                .withRequestBody(matchingJsonPath("$.cardToken", equalTo("tok_123")))
                .willReturn(okJson("{\"authorizationId\":\"auth-1\",\"status\":\"APPROVED\"}")));

        AuthorizeResponse r = client(Duration.ofSeconds(2)).authorize(req);

        assertThat(r.status()).isEqualTo("APPROVED");
        assertThat(r.authorizationId()).isEqualTo("auth-1");
        wm.verify(postRequestedFor(urlEqualTo("/payments/authorize"))
                .withRequestBody(matchingJsonPath("$.amount", equalTo("25.50"))));
    }

    @Test
    @DisplayName("Rechazado: 200 con status DECLINED y motivo")
    void rechazado() {
        wm.stubFor(post("/payments/authorize")
                .willReturn(okJson("{\"authorizationId\":null,\"status\":\"DECLINED\",\"reason\":\"INSUFFICIENT_FUNDS\"}")));

        AuthorizeResponse r = client(Duration.ofSeconds(2)).authorize(req);

        assertThat(r.status()).isEqualTo("DECLINED");
        assertThat(r.reason()).isEqualTo("INSUFFICIENT_FUNDS");
    }

    @Test
    @DisplayName("400: PaymentException con httpStatus 400")
    void badRequest() {
        wm.stubFor(post("/payments/authorize").willReturn(badRequest()));

        assertThatThrownBy(() -> client(Duration.ofSeconds(2)).authorize(req))
                .isInstanceOfSatisfying(PaymentException.class, e -> assertThat(e.getHttpStatus()).isEqualTo(400));
    }

    @Test
    @DisplayName("503: PaymentException con httpStatus 503")
    void servicioNoDisponible() {
        wm.stubFor(post("/payments/authorize").willReturn(serviceUnavailable()));

        assertThatThrownBy(() -> client(Duration.ofSeconds(2)).authorize(req))
                .isInstanceOfSatisfying(PaymentException.class, e -> assertThat(e.getHttpStatus()).isEqualTo(503));
    }

    @Test
    @DisplayName("Timeout: respuesta lenta (fixedDelay) provoca PaymentException")
    void timeout() {
        wm.stubFor(post("/payments/authorize")
                .willReturn(okJson("{\"status\":\"APPROVED\"}").withFixedDelay(1500)));

        assertThatThrownBy(() -> client(Duration.ofMillis(300)).authorize(req))
                .isInstanceOf(PaymentException.class);
    }
}
