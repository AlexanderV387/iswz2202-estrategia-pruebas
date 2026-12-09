package com.udla.pruebas.commission;

import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;

/**
 * Tramos por defecto:
 * <ul>
 *   <li>monto menor a 1000: 2%</li>
 *   <li>monto desde 1000 y menor a 5000: 3.5%</li>
 *   <li>monto desde 5000: 5%</li>
 * </ul>
 */
@Component
public class DefaultTierProvider implements TierProvider {

    private static final List<Tier> TIERS = List.of(
            new Tier(new BigDecimal("0"), new BigDecimal("0.02")),
            new Tier(new BigDecimal("1000"), new BigDecimal("0.035")),
            new Tier(new BigDecimal("5000"), new BigDecimal("0.05")));

    @Override
    public List<Tier> tiers() {
        return TIERS;
    }
}
