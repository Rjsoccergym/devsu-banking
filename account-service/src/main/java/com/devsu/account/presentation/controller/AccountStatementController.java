package com.devsu.account.presentation.controller;

import com.devsu.account.application.dto.response.AccountStatementResponse;
import com.devsu.account.application.port.in.GenerateAccountStatementUseCase;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;

@RestController
@RequestMapping("/reportes")
public class AccountStatementController {

    private final GenerateAccountStatementUseCase generateAccountStatementUseCase;

    public AccountStatementController(
            GenerateAccountStatementUseCase generateAccountStatementUseCase
    ) {
        this.generateAccountStatementUseCase = generateAccountStatementUseCase;
    }

    @GetMapping
    public ResponseEntity<AccountStatementResponse> generate(
            @RequestParam("clienteId") Long clienteId,

            @RequestParam("fechaDesde")
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate fechaDesde,

            @RequestParam("fechaHasta")
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate fechaHasta
    ) {
        AccountStatementResponse report =
                generateAccountStatementUseCase.generate(
                        clienteId,
                        fechaDesde,
                        fechaHasta
                );

        return ResponseEntity.ok(report);
    }
}
