package com.devsu.account.application.port.out;

import com.devsu.account.domain.model.Transaction;
import com.devsu.account.domain.model.TransactionRecordType;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface TransactionRepositoryPort {

    List<Transaction> findByAccount(String numeroCuenta);

    List<Transaction> findByAccountAndDateRange(
            String numeroCuenta,
            LocalDateTime fechaDesde,
            LocalDateTime fechaHasta
    );

    Optional<Transaction> findById(Long movimientoId);

    Optional<Transaction> findByReferenceAndRecordType(
            Long movimientoReferenciaId,
            TransactionRecordType tipoRegistro
    );

    Optional<String> findAccountNumberByMovementId(Long movimientoId);

}
