package application.port.in;

import application.dto.response.AccountStatementResponse;

import java.time.LocalDate;

public interface GenerateAccountStatementUseCase {

    AccountStatementResponse generate(
            Long clienteId,
            LocalDate fechaDesde,
            LocalDate fechaHasta
    );

}
