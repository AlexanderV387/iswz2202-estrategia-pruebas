package com.udla.pruebas.transaction;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public interface TransactionRepository extends JpaRepository<Transaction, Long> {

    /** Rango CERRADO: incluye {@code from} y {@code to}. Ordenado de la mas antigua a la mas reciente. */
    List<Transaction> findByCreatedAtBetweenOrderByCreatedAtAsc(LocalDateTime from, LocalDateTime to);

    /** Rango cerrado filtrado por cuenta. */
    List<Transaction> findByAccountIdAndCreatedAtBetweenOrderByCreatedAtAsc(
            String accountId, LocalDateTime from, LocalDateTime to);

    /**
     * Suma de montos de una cuenta en un rango SEMIABIERTO [from, to): incluye {@code from}
     * y excluye {@code to}. Devuelve null si no hay transacciones en el rango.
     */
    @Query("select sum(t.amount) from Transaction t "
            + "where t.accountId = :accountId and t.createdAt >= :from and t.createdAt < :to")
    BigDecimal sumAmountByAccountInRange(@Param("accountId") String accountId,
                                         @Param("from") LocalDateTime from,
                                         @Param("to") LocalDateTime to);
}
