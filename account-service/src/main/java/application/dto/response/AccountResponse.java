package application.dto.response;

import domain.model.AccountType;

import java.math.BigDecimal;

public record AccountResponse(
        String numeroCuenta,
        Long clienteId,
        AccountType tipo,
        BigDecimal saldoInicial,
        BigDecimal saldoActual,
        boolean estado
) {
}
