package com.devsu.account.presentation.controller;

import com.devsu.account.application.dto.response.TransactionResponse;
import com.devsu.account.application.port.in.RegisterTransactionUseCase;
import com.devsu.account.application.port.in.GetAccountTransactionsUseCase;
import com.devsu.account.presentation.dto.request.RegisterTransactionHttpRequest;
import com.devsu.account.presentation.mapper.AccountPresentationMapper;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/movimientos")
public class TransactionController {

    private final RegisterTransactionUseCase registerTransactionUseCase;
    private final GetAccountTransactionsUseCase getAccountTransactionsUseCase;
    private final AccountPresentationMapper mapper;

    public TransactionController(
            RegisterTransactionUseCase registerTransactionUseCase,
            GetAccountTransactionsUseCase getAccountTransactionsUseCase,
            AccountPresentationMapper mapper
    ) {
        this.registerTransactionUseCase = registerTransactionUseCase;
        this.getAccountTransactionsUseCase = getAccountTransactionsUseCase;
        this.mapper = mapper;
    }

    @PostMapping
    public ResponseEntity<TransactionResponse> register(
            @RequestParam("numeroCuenta") String numeroCuenta,
            @Valid @RequestBody RegisterTransactionHttpRequest request
    ) {
        var transaction = registerTransactionUseCase.register(
                numeroCuenta,
                mapper.toApplication(request)
        );

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(transaction);
    }

    @GetMapping("/{numeroCuenta}")
    public ResponseEntity<List<TransactionResponse>> getByAccount(
            @PathVariable("numeroCuenta") String numeroCuenta
    ) {
        return ResponseEntity.ok(
                getAccountTransactionsUseCase.getByAccount(numeroCuenta)
        );
    }
}