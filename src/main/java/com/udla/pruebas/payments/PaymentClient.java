package com.udla.pruebas.payments;

import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

/** Cliente (consumer) del endpoint POST /payments/authorize del proveedor de pagos. */
public class PaymentClient {

    private final String baseUrl;
    private final Duration timeout;
    private final HttpClient http = HttpClient.newHttpClient();
    private final ObjectMapper mapper = new ObjectMapper();

    public PaymentClient(String baseUrl, Duration timeout) {
        this.baseUrl = baseUrl;
        this.timeout = timeout;
    }

    public AuthorizeResponse authorize(AuthorizeRequest req) {
        try {
            HttpRequest request = HttpRequest.newBuilder(URI.create(baseUrl + "/payments/authorize"))
                    .timeout(timeout)
                    .header("Content-Type", "application/json")
                    .header("Accept", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(mapper.writeValueAsString(req)))
                    .build();
            HttpResponse<String> res = http.send(request, HttpResponse.BodyHandlers.ofString());
            if (res.statusCode() != 200) {
                throw new PaymentException("El proveedor respondio " + res.statusCode(), res.statusCode());
            }
            return mapper.readValue(res.body(), AuthorizeResponse.class);
        } catch (IOException e) {
            throw new PaymentException("Error de comunicacion con el proveedor: " + e.getMessage(), e);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new PaymentException("Llamada interrumpida", e);
        }
    }
}
