package application.dto.request;

import domain.model.AccountType;

public record UpdateAccountRequest(
        AccountType tipo,
        boolean estado
) {
}
