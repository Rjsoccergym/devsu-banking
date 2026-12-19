package com.devsu.account.application.dto.response;

import java.time.LocalDate;
import java.util.List;

public record AccountStatementResponse (
        Long clienteId,
        String nombreCliente,
        String identificacion,
        LocalDate fechaDesde,
        LocalDate fechaHasta,
        List<AccountStatementItemResponse> cuentas
) {
}
