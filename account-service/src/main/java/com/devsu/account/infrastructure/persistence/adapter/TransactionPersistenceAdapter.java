package com.devsu.account.infrastructure.persistence.adapter;

import com.devsu.account.application.port.out.TransactionRepositoryPort;
import com.devsu.account.domain.model.Transaction;
import com.devsu.account.domain.model.TransactionRecordType;
import com.devsu.account.infrastructure.persistence.entity.TransactionRecordTypeEnum;
import com.devsu.account.infrastructure.persistence.mapper.TransactionMapper;
import com.devsu.account.infrastructure.persistence.repository.TransactionJpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public class TransactionPersistenceAdapter implements TransactionRepositoryPort {

    private final TransactionJpaRepository transactionJpaRepository;
    private final TransactionMapper transactionMapper;

    public TransactionPersistenceAdapter(
            TransactionJpaRepository transactionJpaRepository,
            TransactionMapper transactionMapper
    ) {
        this.transactionJpaRepository = transactionJpaRepository;
        this.transactionMapper = transactionMapper;
    }

    @Override
    public List<Transaction> findByAccount(String numeroCuenta) {
        return transactionJpaRepository
                .findByNumeroCuentaOrderByFechaDesc(numeroCuenta)
                .stream()
                .map(transactionMapper::toDomain)
                .toList();
    }

    @Override
    public List<Transaction> findByAccountAndDateRange(
            String numeroCuenta,
            LocalDateTime fechaDesde,
            LocalDateTime fechaHasta
    ) {
        return transactionJpaRepository
                .findByNumeroCuentaAndFechaGreaterThanEqualAndFechaLessThanOrderByFechaAsc(
                        numeroCuenta,
                        fechaDesde,
                        fechaHasta
                )
                .stream()
                .map(transactionMapper::toDomain)
                .toList();
    }

    @Override
    public Optional<Transaction> findById(Long movimientoId) {
        return transactionJpaRepository.findById(movimientoId)
                .map(transactionMapper::toDomain);
    }

    @Override
    public Optional<Transaction> findByReferenceAndRecordType(
            Long movimientoReferenciaId,
            TransactionRecordType tipoRegistro
    ) {
        return transactionJpaRepository
                .findByMovimientoReferenciaIdAndTipoRegistro(
                        movimientoReferenciaId,
                        TransactionRecordTypeEnum.valueOf(tipoRegistro.name())
                )
                .map(transactionMapper::toDomain);
    }

    @Override
    public Optional<String> findAccountNumberByMovementId(Long movimientoId) {
        return transactionJpaRepository.findNumeroCuentaByMovimientoId(
                movimientoId
        );
    }

}