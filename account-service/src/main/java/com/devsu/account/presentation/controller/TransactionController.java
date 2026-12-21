package com.devsu.account.presentation.controller;

import com.devsu.account.application.dto.response.TransactionCorrectionResponse;
import com.devsu.account.application.dto.response.TransactionResponse;
import com.devsu.account.application.dto.response.TransactionReversalResponse;
import com.devsu.account.application.port.in.CorrectTransactionUseCase;
import com.devsu.account.application.port.in.RegisterTransactionUseCase;
import com.devsu.account.application.port.in.GetAccountTransactionsUseCase;
import com.devsu.account.application.port.in.ReverseTransactionUseCase;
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
    private final ReverseTransactionUseCase reverseTransactionUseCase;
    private final CorrectTransactionUseCase correctTransactionUseCase;
    private final AccountPresentationMapper mapper;

    public TransactionController(
            RegisterTransactionUseCase registerTransactionUseCase,
            GetAccountTransactionsUseCase getAccountTransactionsUseCase,
            ReverseTransactionUseCase reverseTransactionUseCase,
            CorrectTransactionUseCase correctTransactionUseCase,
            AccountPresentationMapper mapper
    ) {
        this.registerTransactionUseCase = registerTransactionUseCase;
        this.getAccountTransactionsUseCase = getAccountTransactionsUseCase;
        this.reverseTransactionUseCase = reverseTransactionUseCase;
        this.correctTransactionUseCase = correctTransactionUseCase;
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

    @PostMapping("/{movimientoId}/reversion")
    public ResponseEntity<TransactionReversalResponse> reverse(
            @PathVariable("movimientoId") Long movimientoId
    ) {
        TransactionReversalResponse response =
                reverseTransactionUseCase.reverse(movimientoId);

        return ResponseEntity.ok(response);
    }

    @PutMapping("/{movimientoId}")
    public ResponseEntity<TransactionCorrectionResponse> correct(
            @PathVariable("movimientoId") Long movimientoId,
            @Valid @RequestBody RegisterTransactionHttpRequest request
    ) {
        TransactionCorrectionResponse response =
                correctTransactionUseCase.correct(
                        movimientoId,
                        mapper.toApplication(request)
                );

        return ResponseEntity.ok(response);
    }
}