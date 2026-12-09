package com.udla.pruebas.commission;

import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Comparator;
import java.util.List;

/**
 * Calcula la comision de una venta segun tramos (tiers).
 * Se aplica la tasa del tramo mas alto cuyo minimo sea menor o igual al monto,
 * y el resultado se redondea a 2 decimales con HALF_UP.
 */
@Service
public class CommissionService {

    private static final int SCALE = 2;

    private final TierProvider tierProvider;
    private final CommissionAuditor auditor;

    public CommissionService(TierProvider tierProvider, CommissionAuditor auditor) {
        this.tierProvider = tierProvider;
        this.auditor = auditor;
    }

    public BigDecimal calculate(BigDecimal amount) {
        if (amount == null) {
            throw new IllegalArgumentException("El monto es obligatorio");
        }
        if (amount.signum() < 0) {
            throw new IllegalArgumentException("El monto no puede ser negativo");
        }

        List<Tier> tiers = tierProvider.tiers();
        if (tiers == null || tiers.isEmpty()) {
            throw new IllegalStateException("No hay tramos de comision configurados");
        }

        Tier applicable = tiers.stream()
                .filter(t -> amount.compareTo(t.minInclusive()) >= 0)
                .max(Comparator.comparing(Tier::minInclusive))
                .orElseThrow(() -> new IllegalStateException("Ningun tramo aplica al monto " + amount));

        BigDecimal commission = amount.multiply(applicable.rate()).setScale(SCALE, RoundingMode.HALF_UP);
        auditor.registrar(amount, commission);
        return commission;
    }
}
