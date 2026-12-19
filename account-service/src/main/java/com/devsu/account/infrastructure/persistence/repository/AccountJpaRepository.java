package com.devsu.account.infrastructure.persistence.repository;

import com.devsu.account.infrastructure.persistence.entity.AccountEntity;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface AccountJpaRepository extends JpaRepository<AccountEntity, String> {

    Optional<AccountEntity> findByNumeroCuenta(String numeroCuenta);

    List<AccountEntity> findByClienteId(Long clienteId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
            SELECT account
            FROM AccountEntity account
            WHERE account.numeroCuenta = :numeroCuenta
            """)
    Optional<AccountEntity> findByNumeroCuentaForUpdate(
            @Param("numeroCuenta") String numeroCuenta
    );

}