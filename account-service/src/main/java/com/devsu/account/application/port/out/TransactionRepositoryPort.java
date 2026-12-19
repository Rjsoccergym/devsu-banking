package com.devsu.account.application.port.out;

import com.devsu.account.domain.model.Transaction;

import java.time.LocalDateTime;
import java.util.List;

public interface TransactionRepositoryPort {

    List<Transaction> findByAccount(String numeroCuenta);

    List<Transaction> findByAccountAndDateRange(
            String numeroCuenta,
            LocalDateTime fechaDesde,
            LocalDateTime fechaHasta
    );

}
