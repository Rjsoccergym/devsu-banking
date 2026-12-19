package com.devsu.account.infrastructure.persistence.adapter;

import com.devsu.account.application.exception.AccountNotFoundException;
import com.devsu.account.application.port.out.AccountTransactionPort;
import com.devsu.account.domain.model.Account;
import com.devsu.account.domain.model.Transaction;
import com.devsu.account.infrastructure.persistence.mapper.AccountMapper;
import com.devsu.account.infrastructure.persistence.mapper.TransactionMapper;
import com.devsu.account.infrastructure.persistence.repository.AccountJpaRepository;
import com.devsu.account.infrastructure.persistence.repository.TransactionJpaRepository;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.function.Function;

@Component
public class AccountTransactionAdapter implements AccountTransactionPort {

    private final AccountJpaRepository accountJpaRepository;
    private final TransactionJpaRepository transactionJpaRepository;
    private final AccountMapper accountMapper;
    private final TransactionMapper transactionMapper;

    public AccountTransactionAdapter(
            AccountJpaRepository accountJpaRepository,
            TransactionJpaRepository transactionJpaRepository,
            AccountMapper accountMapper,
            TransactionMapper transactionMapper
    ) {
        this.accountJpaRepository = accountJpaRepository;
        this.transactionJpaRepository = transactionJpaRepository;
        this.accountMapper = accountMapper;
        this.transactionMapper = transactionMapper;
    }

    @Override
    @Transactional
    public Transaction execute(
            String numeroCuenta,
            Function<Account, Transaction> operation
    ) {
        var accountEntity = accountJpaRepository
                .findByNumeroCuentaForUpdate(numeroCuenta)
                .orElseThrow(() ->
                        new AccountNotFoundException(numeroCuenta)
                );

        Account account = accountMapper.toDomain(accountEntity);

        Transaction transaction = operation.apply(account);

        accountEntity.actualizarSaldo(account.getSaldoActual());

        var transactionEntity = transactionMapper.toEntity(
                transaction,
                numeroCuenta
        );

        var savedTransaction = transactionJpaRepository.save(
                transactionEntity
        );

        return transactionMapper.toDomain(savedTransaction);
    }
}