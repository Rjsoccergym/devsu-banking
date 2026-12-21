package com.devsu.account.presentation.mapper;

import com.devsu.account.application.dto.request.CreateAccountRequest;
import com.devsu.account.application.dto.request.RegisterTransactionRequest;
import com.devsu.account.application.dto.request.UpdateAccountRequest;
import com.devsu.account.presentation.dto.request.CreateAccountHttpRequest;
import com.devsu.account.presentation.dto.request.RegisterTransactionHttpRequest;
import com.devsu.account.presentation.dto.request.UpdateAccountHttpRequest;
import org.springframework.stereotype.Component;

@Component
public class AccountPresentationMapper {

    public CreateAccountRequest toApplication(
            CreateAccountHttpRequest request
    ) {
        return new CreateAccountRequest(
                request.numeroCuenta(),
                request.clienteId(),
                request.tipo(),
                request.saldoInicial(),
                request.estado()
        );
    }

    public UpdateAccountRequest toApplication(
            UpdateAccountHttpRequest request
    ) {
        return new UpdateAccountRequest(
                request.tipo(),
                request.estado()
        );
    }

    public RegisterTransactionRequest toApplication(
            RegisterTransactionHttpRequest request
    ) {
        return new RegisterTransactionRequest(
                request.tipo(),
                request.valor()
        );
    }
}