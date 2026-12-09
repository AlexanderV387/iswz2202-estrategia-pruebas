package com.udla.pruebas.commission;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component
public class LogCommissionAuditor implements CommissionAuditor {

    private static final Logger LOG = LoggerFactory.getLogger(LogCommissionAuditor.class);

    @Override
    public void registrar(BigDecimal monto, BigDecimal comision) {
        LOG.info("Comision calculada: monto={} comision={}", monto, comision);
    }
}
