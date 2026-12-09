package com.udla.pruebas.commission;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Ejercicio A: tests de limites de tramo y de redondeo (HALF_UP a 2 decimales).
 * Usa los tramos reales (DefaultTierProvider) y un auditor vacio, sin Mockito.
 */
class CommissionServiceBoundaryTest {

    private final CommissionService service =
            new CommissionService(new DefaultTierProvider(), (monto, comision) -> { });

    @ParameterizedTest(name = "monto {0} -> comision {1}")
    @DisplayName("Limites entre tramos (1000 y 5000)")
    @CsvSource({
            "0,        0.00",
            "0.01,     0.00",
            "500,      10.00",
            "999.99,   20.00",
            "1000,     35.00",
            "1000.01,  35.00",
            "4999.99,  175.00",
            "5000,     250.00",
            "5000.01,  250.00",
            "10000,    500.00"
    })
    void limitesDeTramo(String monto, String esperado) {
        assertThat(service.calculate(new BigDecimal(monto))).isEqualTo(new BigDecimal(esperado));
    }

    @ParameterizedTest(name = "monto {0} -> comision {1}")
    @DisplayName("Redondeo HALF_UP a 2 decimales")
    @CsvSource({
            "0.25,      0.01",
            "1.25,      0.03",
            "33.33,     0.67",
            "1234.56,   43.21",
            "12345.67,  617.28"
    })
    void redondeoHalfUp(String monto, String esperado) {
        BigDecimal comision = service.calculate(new BigDecimal(monto));

        assertThat(comision).isEqualTo(new BigDecimal(esperado));
        assertThat(comision.scale()).isEqualTo(2);
    }
}
