package com.udla.pruebas.payments;

import java.math.BigDecimal;

public record AuthorizeRequest(String cardToken, BigDecimal amount, String currency, String merchantId) { }
