package com.devsu.account.application.port.out;

import com.devsu.account.domain.model.Account;

import java.util.List;
import java.util.Optional;

public interface AccountRepositoryPort {

    Account save(Account account);

    Optional<Account> findByNumber(String numeroCuenta);

    List<Account> findAll();

    List<Account> findByClienteId(Long clienteId);

    boolean existsByNumber(String numeroCuenta);

}