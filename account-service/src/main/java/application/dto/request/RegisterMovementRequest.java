package application.dto.request;

import domain.model.TransactionType;

import java.math.BigDecimal;

public record RegisterMovementRequest(
        TransactionType tipo,
        BigDecimal valor
) {
}
