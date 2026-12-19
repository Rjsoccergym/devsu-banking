package com.devsu.account.infrastructure.configuration;

import com.devsu.account.application.service.AccountApplicationService;
import com.devsu.account.application.port.out.AccountRepositoryPort;
import com.devsu.account.application.port.out.AccountTransactionPort;
import com.devsu.account.application.port.out.CustomerQueryPort;
import com.devsu.account.application.port.out.TransactionRepositoryPort;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Clock;
import java.time.ZoneId;

@Configuration
public class AccountApplicationConfiguration {

    @Bean
    public Clock clock() {
        return Clock.system(ZoneId.of("America/Bogota"));
    }

    @Bean
    public AccountApplicationService accountApplicationService(
            AccountRepositoryPort accountRepository,
            TransactionRepositoryPort transactionRepository,
            AccountTransactionPort accountTransaction,
            CustomerQueryPort customerQuery,
            Clock clock
    ) {
        return new AccountApplicationService(
                accountRepository,
                transactionRepository,
                accountTransaction,
                customerQuery,
                clock
        );
    }
}