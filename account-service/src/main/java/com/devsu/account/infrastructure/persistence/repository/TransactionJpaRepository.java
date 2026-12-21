package com.devsu.account.infrastructure.persistence.repository;

import com.devsu.account.infrastructure.persistence.entity.TransactionEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;

public interface TransactionJpaRepository extends JpaRepository<TransactionEntity, Long> {

    List<TransactionEntity> findByNumeroCuentaOrderByFechaDesc(
            String numeroCuenta
    );

    List<TransactionEntity>
    findByNumeroCuentaAndFechaGreaterThanEqualAndFechaLessThanOrderByFechaAsc(
            String numeroCuenta,
            LocalDateTime fechaDesde,
            LocalDateTime fechaHasta
    );

}