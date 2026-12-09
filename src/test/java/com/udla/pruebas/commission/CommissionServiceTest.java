package com.udla.pruebas.commission;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

/**
 * Ejercicio A (Mockito): se aisla CommissionService mockeando sus colaboradores
 * (TierProvider y CommissionAuditor) y se verifica tanto el resultado como las interacciones.
 */
@ExtendWith(MockitoExtension.class)
class CommissionServiceTest {

    private static final List<Tier> TIERS = List.of(
            new Tier(new BigDecimal("0"), new BigDecimal("0.02")),
            new Tier(new BigDecimal("1000"), new BigDecimal("0.035")),
            new Tier(new BigDecimal("5000"), new BigDecimal("0.05")));

    @Mock
    private TierProvider tierProvider;

    @Mock
    private CommissionAuditor auditor;

    private CommissionService service;

    @BeforeEach
    void setUp() {
        service = new CommissionService(tierProvider, auditor);
    }

    @Test
    @DisplayName("Aplica 2% en el primer tramo y registra la comision en el auditor")
    void aplicaPrimerTramoYAudita() {
        when(tierProvider.tiers()).thenReturn(TIERS);
        BigDecimal monto = new BigDecimal("500");

        BigDecimal comision = service.calculate(monto);

        assertThat(comision).isEqualTo(new BigDecimal("10.00"));
        verify(auditor).registrar(monto, new BigDecimal("10.00"));
    }

    @Test
    @DisplayName("El auditor recibe exactamente el monto original y la comision redondeada")
    void auditorRecibeMontoYComision() {
        when(tierProvider.tiers()).thenReturn(TIERS);
        ArgumentCaptor<BigDecimal> montoCaptor = ArgumentCaptor.forClass(BigDecimal.class);
        ArgumentCaptor<BigDecimal> comisionCaptor = ArgumentCaptor.forClass(BigDecimal.class);

        service.calculate(new BigDecimal("1234.56"));

        verify(auditor).registrar(montoCaptor.capture(), comisionCaptor.capture());
        assertThat(montoCaptor.getValue()).isEqualByComparingTo("1234.56");
        assertThat(comisionCaptor.getValue()).isEqualTo(new BigDecimal("43.21"));
    }

    @Test
    @DisplayName("Funciona aunque el proveedor entregue los tramos desordenados")
    void tramosDesordenados() {
        when(tierProvider.tiers()).thenReturn(List.of(
                new Tier(new BigDecimal("5000"), new BigDecimal("0.05")),
                new Tier(new BigDecimal("0"), new BigDecimal("0.02")),
                new Tier(new BigDecimal("1000"), new BigDecimal("0.035"))));

        assertThat(service.calculate(new BigDecimal("1500"))).isEqualTo(new BigDecimal("52.50"));
    }

    @Test
    @DisplayName("Monto nulo: lanza IllegalArgumentException y no toca a los colaboradores")
    void montoNulo() {
        assertThatThrownBy(() -> service.calculate(null))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("obligatorio");

        verifyNoInteractions(tierProvider, auditor);
    }

    @Test
    @DisplayName("Monto negativo: lanza IllegalArgumentException y no toca a los colaboradores")
    void montoNegativo() {
        assertThatThrownBy(() -> service.calculate(new BigDecimal("-0.01")))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("negativo");

        verifyNoInteractions(tierProvider, auditor);
    }

    @Test
    @DisplayName("Monto cero es valido: comision 0.00 y se audita")
    void montoCero() {
        when(tierProvider.tiers()).thenReturn(TIERS);

        assertThat(service.calculate(BigDecimal.ZERO)).isEqualTo(new BigDecimal("0.00"));
        verify(auditor).registrar(BigDecimal.ZERO, new BigDecimal("0.00"));
    }

    @Test
    @DisplayName("Sin tramos configurados: IllegalStateException y no se audita")
    void sinTramos() {
        when(tierProvider.tiers()).thenReturn(List.of());

        assertThatThrownBy(() -> service.calculate(BigDecimal.TEN))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("tramos");

        verifyNoInteractions(auditor);
    }

    @Test
    @DisplayName("Proveedor devuelve null: IllegalStateException")
    void proveedorDevuelveNull() {
        when(tierProvider.tiers()).thenReturn(null);

        assertThatThrownBy(() -> service.calculate(BigDecimal.TEN))
                .isInstanceOf(IllegalStateException.class);

        verifyNoInteractions(auditor);
    }

    @Test
    @DisplayName("Si ningun tramo cubre el monto: IllegalStateException y no se audita")
    void ningunTramoAplica() {
        when(tierProvider.tiers()).thenReturn(List.of(new Tier(new BigDecimal("100"), new BigDecimal("0.10"))));

        assertThatThrownBy(() -> service.calculate(new BigDecimal("50")))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("Ningun tramo");

        verifyNoInteractions(auditor);
    }
}
