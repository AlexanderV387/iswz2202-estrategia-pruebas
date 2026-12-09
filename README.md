# Estrategia de Pruebas – ISWZ2202
Alexander Vinueza – UDLA. Java 17, Spring Boot 3.3.4, Maven.

## Estructura
| Ejercicio | Codigo | Pruebas |
|---|---|---|
| A. Unit + Mockito + PIT | `commission/` (CommissionService, tramos 0→2 %, 1000→3.5 %, 5000→5 %) | `CommissionServiceTest` (Mockito), `CommissionServiceBoundaryTest` (limites y redondeo HALF_UP) |
| B. Integracion + BD | `transaction/` (Transaction, TransactionRepository: rango cerrado y suma semiabierta) | `TransactionRepositoryH2Test` (@DataJpaTest/H2) → `TransactionRepositoryPostgresIT` (Postgres con Testcontainers) |
| C. Contratos + WireMock | `payments/` (PaymentClient → POST /payments/authorize) | `PaymentAuthorizePactTest` (contrato Pact), `PaymentClientWireMockTest` (aprobado, rechazado, 400, 503, timeout) |

## Como ejecutar
```
./mvnw test                                                   # todo (Postgres IT necesita Docker; sin Docker se omite)
./mvnw test -Dtest=TransactionRepositoryPostgresIT            # solo Testcontainers
./mvnw test-compile org.pitest:pitest-maven:mutationCoverage  # mutation testing
```
Reportes: PIT → `target/pit-reports/index.html`; contrato Pact → `target/pacts/commission-app-payments-provider.json` (copia de referencia en `docs/pacts/`).

## Decisiones de diseno
- Dinero con `BigDecimal`, escala 2, `RoundingMode.HALF_UP`. Casos que distinguen HALF_UP de HALF_EVEN: 0.25→0.01 y 1.25→0.03.
- Limites: el tramo es inclusivo en su minimo (1000 → 3.5 %, 999.99 → 2 %).
- `findByCreatedAtBetween` es cerrado (incluye ambos extremos); la suma usa rango semiabierto [from, to) para evitar contar dos veces en periodos contiguos.
- Mockito: se verifican resultado e interacciones (`verifyNoInteractions` cuando la validacion falla, `ArgumentCaptor` sobre el auditor).

## Analisis de mutantes (PIT)
Umbral configurado: 80 %. Mutantes revisados a mano sobre `calculate` (cambiar `>=` por `>`, quitar validaciones, cambiar RoundingMode, quitar la auditoria, etc.): los tests con valores frontera, mensajes exactos y `verifyNoInteractions` estan pensados para matarlos. **Pegar aqui el puntaje real tras correr PIT:** `Mutation score: __ %`.

## Nota de honestidad
La logica de CommissionService se valido con un arnes Java simple. Las pruebas Maven (Mockito, @DataJpaTest, Testcontainers, Pact, WireMock) y PIT no pudieron ejecutarse donde se genero el proyecto (sin acceso a Maven Central). Si alguna version del `pom.xml` no resuelve (pitest, pact, wiremock), subirla a la ultima disponible.
