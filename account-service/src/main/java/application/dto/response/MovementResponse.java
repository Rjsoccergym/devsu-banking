package application.dto.response;

import domain.model.TransactionType;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record MovementResponse (
        Long movimientoId,
        String numeroCuenta,
        LocalDateTime fecha,
        TransactionType tipo,
        BigDecimal valor,
        BigDecimal saldo
) {
}
