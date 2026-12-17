package application.port.out;

import domain.model.Transaction;

import java.time.LocalDateTime;
import java.util.List;

public interface MovementRepositoryPort {

    List<Transaction> findByAccount(String numeroCuenta);

    List<Transaction> findByAccountAndDateRange(
            String numeroCuenta,
            LocalDateTime fechaDesde,
            LocalDateTime fechaHasta
    );

}
