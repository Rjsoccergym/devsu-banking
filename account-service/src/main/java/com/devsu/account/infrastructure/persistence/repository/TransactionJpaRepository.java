package com.devsu.account.infrastructure.persistence.repository;

import com.devsu.account.infrastructure.persistence.entity.TransactionEntity;
import com.devsu.account.infrastructure.persistence.entity.TransactionRecordTypeEnum;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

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

    Optional<TransactionEntity> findByMovimientoReferenciaIdAndTipoRegistro(
            Long movimientoReferenciaId,
            TransactionRecordTypeEnum tipoRegistro
    );

    @Query("""
        SELECT t.numeroCuenta
        FROM TransactionEntity t
        WHERE t.movimientoId = :movimientoId
        """)
    Optional<String> findNumeroCuentaByMovimientoId(
            @Param("movimientoId") Long movimientoId
    );

}