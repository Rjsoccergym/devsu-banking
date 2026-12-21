package com.devsu.account.infrastructure.persistence;

import com.devsu.account.application.port.out.AccountTransactionPort;
import com.devsu.account.domain.exception.InsufficientFundsException;
import com.devsu.account.domain.model.Transaction;
import com.devsu.account.domain.model.TransactionRecordType;
import com.devsu.account.domain.model.TransactionType;
import com.devsu.account.infrastructure.persistence.adapter.AccountTransactionAdapter;
import com.devsu.account.infrastructure.persistence.mapper.AccountMapper;
import com.devsu.account.infrastructure.persistence.mapper.TransactionMapper;

import jakarta.persistence.EntityManager;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.JdbcTemplate;

import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.math.BigDecimal;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertNotNull;

@DataJpaTest
@AutoConfigureTestDatabase(
        replace = AutoConfigureTestDatabase.Replace.NONE
)
@Testcontainers
@Import({
        AccountTransactionAdapter.class,
        AccountMapper.class,
        TransactionMapper.class
})
class AccountTransactionIntegrationTest {

    private static final String ACCOUNT_NUMBER = "478758";

    @Container
    static final PostgreSQLContainer<?> POSTGRES =
            new PostgreSQLContainer<>("postgres:16-alpine")
                    .withDatabaseName("account_test")
                    .withUsername("test_user")
                    .withPassword("test_password")
                    .withInitScript("sql/account-schema.sql");

    @DynamicPropertySource
    static void configureProperties(
            DynamicPropertyRegistry registry
    ) {
        registry.add("spring.datasource.url", POSTGRES::getJdbcUrl);
        registry.add("spring.datasource.username", POSTGRES::getUsername);
        registry.add("spring.datasource.password", POSTGRES::getPassword);
        registry.add(
                "spring.datasource.driver-class-name",
                POSTGRES::getDriverClassName
        );
        registry.add(
                "spring.jpa.hibernate.ddl-auto",
                () -> "validate"
        );
    }

    @Autowired
    private AccountTransactionPort accountTransactionPort;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private EntityManager entityManager;

    @BeforeEach
    void setUp() {

        jdbcTemplate.update(
                """
                INSERT INTO clientes_locales (
                    cliente_id,
                    nombre,
                    identificacion,
                    estado,
                    updated_at
                )
                VALUES (?, ?, ?, ?, ?)
                """,
                1L,
                "Jose Lema",
                "1234567890",
                true,
                Timestamp.valueOf(
                        LocalDateTime.of(2026, 12, 21, 10, 0)
                )
        );

        jdbcTemplate.update(
                """
                INSERT INTO cuentas (
                    numero_cuenta,
                    cliente_id,
                    tipo,
                    saldo_inicial,
                    saldo_actual,
                    estado
                )
                VALUES (?, ?, ?, ?, ?, ?)
                """,
                ACCOUNT_NUMBER,
                1L,
                "AHORROS",
                new BigDecimal("2000.00"),
                new BigDecimal("2000.00"),
                true
        );
    }

    @Test
    void shouldPersistDepositAndUpdateAccountBalance() {

        Transaction result = accountTransactionPort.execute(
                ACCOUNT_NUMBER,
                account -> account.registrarDeposito(
                        new BigDecimal("300.00"),
                        date(11)
                )
        );

        entityManager.flush();

        assertNotNull(result.getId());
        assertEquals(TransactionType.DEPOSITO, result.getTipo());
        assertEquals(new BigDecimal("300.00"), result.getValor());
        assertEquals(new BigDecimal("2300.00"), result.getSaldo());

        assertEquals(
                new BigDecimal("2300.00"),
                getBalance()
        );

        assertEquals(1, getMovementCount());
    }

    @Test
    void shouldNotPersistMovementWhenWithdrawalHasInsufficientFunds() {

        assertThrows(
                InsufficientFundsException.class,
                () -> accountTransactionPort.execute(
                        ACCOUNT_NUMBER,
                        account -> account.registrarRetiro(
                                new BigDecimal("2500.00"),
                                date(12)
                        )
                )
        );

        assertEquals(new BigDecimal("2000.00"), getBalance());
        assertEquals(0, getMovementCount());
    }

    @Test
    void shouldReverseDepositWithCompensatingWithdrawal() {

        Transaction original = accountTransactionPort.execute(
                ACCOUNT_NUMBER,
                account -> account.registrarDeposito(
                        new BigDecimal("300.00"),
                        date(11)
                )
        );

        List<Transaction> reversal = accountTransactionPort.executeMultiple(
                ACCOUNT_NUMBER,
                account -> List.of(
                        account.registrarReversa(
                                TransactionType.RETIRO,
                                original.getValor(),
                                date(12),
                                original.getId()
                        )
                )
        );

        entityManager.flush();

        assertEquals(1, reversal.size());
        assertNotNull(reversal.getFirst().getId());
        assertEquals(
                TransactionType.RETIRO,
                reversal.getFirst().getTipo()
        );
        assertEquals(
                TransactionRecordType.REVERSA,
                reversal.getFirst().getTipoRegistro()
        );
        assertEquals(
                original.getId(),
                reversal.getFirst().getMovimientoReferenciaId()
        );

        assertEquals(new BigDecimal("2000.00"), getBalance());
        assertEquals(2, getMovementCount());
        assertEquals(1, getCountByRecordType("ORIGINAL"));
        assertEquals(1, getCountByRecordType("REVERSA"));
    }

    @Test
    void shouldReverseWithdrawalWithCompensatingDeposit() {

        Transaction original = accountTransactionPort.execute(
                ACCOUNT_NUMBER,
                account -> account.registrarRetiro(
                        new BigDecimal("300.00"),
                        date(11)
                )
        );

        List<Transaction> reversal = accountTransactionPort.executeMultiple(
                ACCOUNT_NUMBER,
                account -> List.of(
                        account.registrarReversa(
                                TransactionType.DEPOSITO,
                                original.getValor(),
                                date(12),
                                original.getId()
                        )
                )
        );

        entityManager.flush();

        assertEquals(
                TransactionType.DEPOSITO,
                reversal.getFirst().getTipo()
        );
        assertEquals(
                TransactionRecordType.REVERSA,
                reversal.getFirst().getTipoRegistro()
        );

        assertEquals(new BigDecimal("2000.00"), getBalance());
        assertEquals(2, getMovementCount());
    }

    @Test
    void shouldCorrectMovementWithReversalAndNewCorrection() {

        Transaction original = accountTransactionPort.execute(
                ACCOUNT_NUMBER,
                account -> account.registrarDeposito(
                        new BigDecimal("300.00"),
                        date(11)
                )
        );

        List<Transaction> transactions = accountTransactionPort.executeMultiple(
                ACCOUNT_NUMBER,
                account -> {
                    Transaction reversal = account.registrarReversa(
                            TransactionType.RETIRO,
                            original.getValor(),
                            date(12),
                            original.getId()
                    );

                    Transaction correction = account.registrarCorreccion(
                            TransactionType.DEPOSITO,
                            new BigDecimal("500.00"),
                            date(13),
                            original.getId()
                    );

                    return List.of(reversal, correction);
                }
        );

        entityManager.flush();

        assertEquals(2, transactions.size());
        assertEquals(
                TransactionRecordType.REVERSA,
                transactions.get(0).getTipoRegistro()
        );
        assertEquals(
                TransactionRecordType.CORRECCION,
                transactions.get(1).getTipoRegistro()
        );

        assertEquals(
                original.getId(),
                transactions.get(0).getMovimientoReferenciaId()
        );
        assertEquals(
                original.getId(),
                transactions.get(1).getMovimientoReferenciaId()
        );

        assertEquals(new BigDecimal("2500.00"), getBalance());
        assertEquals(3, getMovementCount());
        assertEquals(1, getCountByRecordType("ORIGINAL"));
        assertEquals(1, getCountByRecordType("REVERSA"));
        assertEquals(1, getCountByRecordType("CORRECCION"));
    }

    @Test
    void shouldRollbackAllTransactionsWhenReversalHasInsufficientFunds() {

        Transaction original = accountTransactionPort.execute(
                ACCOUNT_NUMBER,
                account -> account.registrarDeposito(
                        new BigDecimal("1500.00"),
                        date(11)
                )
        );

        accountTransactionPort.execute(
                ACCOUNT_NUMBER,
                account -> account.registrarRetiro(
                        new BigDecimal("3000.00"),
                        date(12)
                )
        );

        entityManager.flush();

        assertEquals(new BigDecimal("500.00"), getBalance());
        assertEquals(2, getMovementCount());

        assertThrows(
                InsufficientFundsException.class,
                () -> accountTransactionPort.executeMultiple(
                        ACCOUNT_NUMBER,
                        account -> List.of(
                                account.registrarReversa(
                                        TransactionType.RETIRO,
                                        original.getValor(),
                                        date(13),
                                        original.getId()
                                )
                        )
                )
        );

        entityManager.flush();

        assertEquals(new BigDecimal("500.00"), getBalance());
        assertEquals(2, getMovementCount());
        assertEquals(0, getCountByRecordType("REVERSA"));
    }

    private LocalDateTime date(int hour) {
        return LocalDateTime.of(2026, 12, 21, hour, 0);
    }

    private BigDecimal getBalance() {
        return jdbcTemplate.queryForObject(
                """
                SELECT saldo_actual
                FROM cuentas
                WHERE numero_cuenta = ?
                """,
                BigDecimal.class,
                ACCOUNT_NUMBER
        );
    }

    private Integer getMovementCount() {
        return jdbcTemplate.queryForObject(
                """
                SELECT COUNT(*)
                FROM movimientos
                WHERE numero_cuenta = ?
                """,
                Integer.class,
                ACCOUNT_NUMBER
        );
    }

    private Integer getCountByRecordType(String tipoRegistro) {
        return jdbcTemplate.queryForObject(
                """
                SELECT COUNT(*)
                FROM movimientos
                WHERE numero_cuenta = ?
                  AND tipo_registro = ?
                """,
                Integer.class,
                ACCOUNT_NUMBER,
                tipoRegistro
        );
    }
}
