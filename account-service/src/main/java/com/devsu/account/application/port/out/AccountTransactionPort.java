package com.devsu.account.application.port.out;

import com.devsu.account.domain.model.Account;
import com.devsu.account.domain.model.Transaction;

import java.util.List;
import java.util.function.Function;

public interface AccountTransactionPort {

    Transaction execute(
            String numeroCuenta,
            Function<Account, Transaction> operation
    );

    List<Transaction> executeMultiple(
            String numeroCuenta,
            Function<Account, List<Transaction>> operation
    );

}
