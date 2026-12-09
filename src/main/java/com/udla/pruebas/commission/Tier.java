package com.udla.pruebas.commission;

import java.math.BigDecimal;

/**
 * Tramo de comision: desde {@code minInclusive} (inclusive) se aplica {@code rate}
 * sobre el monto completo de la venta.
 */
public record Tier(BigDecimal minInclusive, BigDecimal rate) {
}
