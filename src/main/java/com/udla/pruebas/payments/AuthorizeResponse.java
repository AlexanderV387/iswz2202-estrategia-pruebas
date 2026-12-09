package com.udla.pruebas.payments;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public record AuthorizeResponse(String authorizationId, String status, String reason) { }
