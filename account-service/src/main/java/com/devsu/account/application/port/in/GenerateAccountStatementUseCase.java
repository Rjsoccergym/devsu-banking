package com.devsu.account.application.port.in;

import com.devsu.account.application.dto.response.AccountStatementResponse;

import java.time.LocalDate;

public interface GenerateAccountStatementUseCase {

    AccountStatementResponse generate(
            Long clienteId,
            LocalDate fechaDesde,
            LocalDate fechaHasta
    );

}
