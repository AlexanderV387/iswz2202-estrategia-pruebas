package com.udla.pruebas.transaction;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Ejercicio B (version 2): las mismas pruebas pero contra Postgres real en un contenedor.
 * Requiere Docker en ejecucion. Sin Docker, la clase se omite (no falla).
 * Ejecutar con: ./mvnw test -Dtest=TransactionRepositoryPostgresIT
 */
@DataJpaTest(properties = "spring.jpa.hibernate.ddl-auto=create-drop")
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@Testcontainers(disabledWithoutDocker = true)
class TransactionRepositoryPostgresIT {

    private static final LocalDateTime T0 = LocalDateTime.of(2026, 12, 1, 0, 0, 0);

    @Container
    @ServiceConnection
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:16-alpine");

    @Autowired
    private TransactionRepository repository;

    @BeforeEach
    void datos() {
        repository.deleteAll();
        repository.save(new Transaction("A1", new BigDecimal("100.00"), "OK", T0));
        repository.save(new Transaction("A1", new BigDecimal("50.50"), "OK", T0.plusDays(1)));
        repository.save(new Transaction("B2", new BigDecimal("10.00"), "OK", T0.plusDays(2)));
        repository.save(new Transaction("A1", new BigDecimal("200.00"), "OK", T0.plusDays(3)));
        repository.save(new Transaction("A1", new BigDecimal("999.00"), "OK", T0.plusDays(10)));
    }

    @Test
    @DisplayName("Postgres: la base real es PostgreSQL")
    void usaPostgresReal() {
        assertThat(postgres.isRunning()).isTrue();
        assertThat(postgres.getJdbcUrl()).startsWith("jdbc:postgresql://");
    }

    @Test
    @DisplayName("Postgres: rango cerrado incluye ambos bordes y viene ordenado")
    void rangoCerradoIncluyeBordes() {
        List<Transaction> r = repository.findByCreatedAtBetweenOrderByCreatedAtAsc(T0, T0.plusDays(3));

        assertThat(r).extracting(Transaction::getCreatedAt)
                .containsExactly(T0, T0.plusDays(1), T0.plusDays(2), T0.plusDays(3));
    }

    @Test
    @DisplayName("Postgres: rango sin datos devuelve lista vacia")
    void rangoVacio() {
        assertThat(repository.findByCreatedAtBetweenOrderByCreatedAtAsc(T0.minusDays(30), T0.minusDays(20)))
                .isEmpty();
    }

    @Test
    @DisplayName("Postgres: filtra por cuenta dentro del rango")
    void filtraPorCuenta() {
        assertThat(repository.findByAccountIdAndCreatedAtBetweenOrderByCreatedAtAsc("A1", T0, T0.plusDays(3)))
                .hasSize(3);
    }

    @Test
    @DisplayName("Postgres: suma semiabierta [from, to)")
    void sumaSemiabierta() {
        assertThat(repository.sumAmountByAccountInRange("A1", T0, T0.plusDays(3)))
                .isEqualByComparingTo("150.50");
    }

    @Test
    @DisplayName("Postgres: suma sin datos devuelve null")
    void sumaSinDatos() {
        assertThat(repository.sumAmountByAccountInRange("ZZZ", T0, T0.plusDays(3))).isNull();
    }
}
