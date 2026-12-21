package com.devsu.account.infrastructure.persistence.mapper;

import com.devsu.account.domain.model.Account;
import com.devsu.account.domain.model.AccountType;

import com.devsu.account.infrastructure.persistence.entity.AccountEntity;
import com.devsu.account.infrastructure.persistence.entity.AccountTypeEnum;

import org.springframework.stereotype.Component;

@Component
public class AccountMapper {

    public AccountEntity toEntity(Account account) {

        return new AccountEntity(
                account.getNumeroCuenta(),
                account.getClienteId(),
                AccountTypeEnum.valueOf(account.getTipoCuenta().name()),
                account.getSaldoInicial(),
                account.getSaldoActual(),
                account.isEstado()
        );
    }

    public Account toDomain(AccountEntity entity) {

        Account account = new Account(
                entity.getNumeroCuenta(),
                entity.getClienteId(),
                AccountType.valueOf(entity.getTipoCuenta().name()),
                entity.getSaldoInicial(),
                entity.isEstado()
        );

        account.restaurarSaldo(entity.getSaldoActual());

        return account;
    }
}