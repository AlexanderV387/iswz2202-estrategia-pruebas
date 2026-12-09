package com.udla.pruebas.transaction;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Ejercicio B (version 1): @DataJpaTest sobre H2 en memoria.
 * Sirve de linea base antes de migrar las mismas pruebas a Postgres con Testcontainers.
 */
@DataJpaTest
class TransactionRepositoryH2Test {

    private static final LocalDateTime T0 = LocalDateTime.of(2026, 12, 1, 0, 0, 0);

    @Autowired
    private TransactionRepository repository;

    @BeforeEach
    void datos() {
        repository.save(new Transaction("A1", new BigDecimal("100.00"), "OK", T0));                    // borde inferior
        repository.save(new Transaction("A1", new BigDecimal("50.50"), "OK", T0.plusDays(1)));
        repository.save(new Transaction("B2", new BigDecimal("10.00"), "OK", T0.plusDays(2)));
        repository.save(new Transaction("A1", new BigDecimal("200.00"), "OK", T0.plusDays(3)));        // borde superior
        repository.save(new Transaction("A1", new BigDecimal("999.00"), "OK", T0.plusDays(10)));       // fuera de rango
    }

    @Test
    @DisplayName("Rango cerrado: incluye ambos bordes, excluye lo de fuera y viene ordenado")
    void rangoCerradoIncluyeBordes() {
        List<Transaction> r = repository.findByCreatedAtBetweenOrderByCreatedAtAsc(T0, T0.plusDays(3));

        assertThat(r).extracting(Transaction::getCreatedAt)
                .containsExactly(T0, T0.plusDays(1), T0.plusDays(2), T0.plusDays(3));
    }

    @Test
    @DisplayName("Rango sin datos devuelve lista vacia")
    void rangoVacio() {
        assertThat(repository.findByCreatedAtBetweenOrderByCreatedAtAsc(T0.minusDays(30), T0.minusDays(20)))
                .isEmpty();
    }

    @Test
    @DisplayName("Filtra por cuenta dentro del rango")
    void filtraPorCuenta() {
        List<Transaction> r = repository
                .findByAccountIdAndCreatedAtBetweenOrderByCreatedAtAsc("A1", T0, T0.plusDays(3));

        assertThat(r).hasSize(3).allMatch(t -> t.getAccountId().equals("A1"));
    }

    @Test
    @DisplayName("Suma en rango semiabierto [from, to): incluye from y excluye to")
    void sumaSemiabierta() {
        BigDecimal suma = repository.sumAmountByAccountInRange("A1", T0, T0.plusDays(3));

        // 100.00 + 50.50 (el del dia 3 queda fuera porque 'to' es exclusivo)
        assertThat(suma).isEqualByComparingTo("150.50");
    }

    @Test
    @DisplayName("Suma sin transacciones devuelve null")
    void sumaSinDatos() {
        assertThat(repository.sumAmountByAccountInRange("ZZZ", T0, T0.plusDays(3))).isNull();
    }
}
