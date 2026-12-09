package com.udla.pruebas.commission;

import java.math.BigDecimal;

/** Registra cada comision calculada. Es una colaboracion que se verifica con Mockito. */
@FunctionalInterface
public interface CommissionAuditor {

    void registrar(BigDecimal monto, BigDecimal comision);
}
