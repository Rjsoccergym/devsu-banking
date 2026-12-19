package com.devsu.account.infrastructure.persistence.adapter;

import com.devsu.account.application.port.out.AccountRepositoryPort;
import com.devsu.account.domain.model.Account;
import com.devsu.account.infrastructure.persistence.mapper.AccountMapper;
import com.devsu.account.infrastructure.persistence.repository.AccountJpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class AccountPersistenceAdapter implements AccountRepositoryPort {

    private final AccountJpaRepository accountJpaRepository;
    private final AccountMapper accountMapper;

    public AccountPersistenceAdapter(
            AccountJpaRepository accountJpaRepository,
            AccountMapper accountMapper
    ) {
        this.accountJpaRepository = accountJpaRepository;
        this.accountMapper = accountMapper;
    }

    @Override
    public Account save(Account account) {
        var entity = accountMapper.toEntity(account);

        var savedEntity = accountJpaRepository.save(entity);

        return accountMapper.toDomain(savedEntity);
    }

    @Override
    public Optional<Account> findByNumber(String numeroCuenta) {
        return accountJpaRepository.findByNumeroCuenta(numeroCuenta)
                .map(accountMapper::toDomain);
    }

    @Override
    public List<Account> findAll() {
        return accountJpaRepository.findAll()
                .stream()
                .map(accountMapper::toDomain)
                .toList();
    }

    @Override
    public List<Account> findByClienteId(Long clienteId) {
        return accountJpaRepository.findByClienteId(clienteId)
                .stream()
                .map(accountMapper::toDomain)
                .toList();
    }

    @Override
    public boolean existsByNumber(String numeroCuenta) {
        return accountJpaRepository.existsById(numeroCuenta);
    }
}