package application.dto.request;

import domain.model.AccountType;

import java.math.BigDecimal;

public record CreateAccountRequest(
        String numeroCuenta,
        Long clienteId,
        AccountType tipo,
        BigDecimal saldoInicial,
        boolean estado
) {
}
