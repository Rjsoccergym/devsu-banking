package com.devsu.account.infrastructure.persistence.mapper;

import com.devsu.account.domain.model.Transaction;
import com.devsu.account.domain.model.TransactionRecordType;
import com.devsu.account.domain.model.TransactionType;
import com.devsu.account.infrastructure.persistence.entity.TransactionEntity;
import com.devsu.account.infrastructure.persistence.entity.TransactionRecordTypeEnum;
import com.devsu.account.infrastructure.persistence.entity.TransactionTypeEnum;

import org.springframework.stereotype.Component;

@Component
public class TransactionMapper {

    public TransactionEntity toEntity(
            Transaction movimiento,
            String numeroCuenta
    ) {
        return new TransactionEntity(
                numeroCuenta,
                movimiento.getFecha(),
                TransactionTypeEnum.valueOf(movimiento.getTipo().name()),
                movimiento.getValor(),
                movimiento.getSaldo(),
                TransactionRecordTypeEnum.valueOf(
                        movimiento.getTipoRegistro().name()
                ),
                movimiento.getMovimientoReferenciaId()
        );
    }

    public Transaction toDomain(TransactionEntity entity) {
        return new Transaction(
                entity.getMovimientoId(),
                entity.getFecha(),
                TransactionType.valueOf(entity.getTipoMovimiento().name()),
                entity.getValor(),
                entity.getSaldo(),
                TransactionRecordType.valueOf(
                        entity.getTipoRegistro().name()
                ),
                entity.getMovimientoReferenciaId()
        );
    }
}