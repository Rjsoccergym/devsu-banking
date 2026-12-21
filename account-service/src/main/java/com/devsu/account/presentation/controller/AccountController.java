package com.devsu.account.presentation.controller;

import com.devsu.account.application.port.in.CreateAccountUseCase;
import com.devsu.account.application.port.in.GetAccountUseCase;
import com.devsu.account.application.port.in.GetAllAccountsUseCase;
import com.devsu.account.application.port.in.UpdateAccountUseCase;
import com.devsu.account.application.dto.response.AccountResponse;
import com.devsu.account.presentation.dto.request.CreateAccountHttpRequest;
import com.devsu.account.presentation.dto.request.UpdateAccountHttpRequest;
import com.devsu.account.presentation.mapper.AccountPresentationMapper;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/cuentas")
public class AccountController {

    private final CreateAccountUseCase createAccountUseCase;
    private final GetAccountUseCase getAccountUseCase;
    private final GetAllAccountsUseCase getAllAccountsUseCase;
    private final UpdateAccountUseCase updateAccountUseCase;
    private final AccountPresentationMapper mapper;

    public AccountController(
            CreateAccountUseCase createAccountUseCase,
            GetAccountUseCase getAccountUseCase,
            GetAllAccountsUseCase getAllAccountsUseCase,
            UpdateAccountUseCase updateAccountUseCase,
            AccountPresentationMapper mapper
    ) {
        this.createAccountUseCase = createAccountUseCase;
        this.getAccountUseCase = getAccountUseCase;
        this.getAllAccountsUseCase = getAllAccountsUseCase;
        this.updateAccountUseCase = updateAccountUseCase;
        this.mapper = mapper;
    }

    @PostMapping
    public ResponseEntity<AccountResponse> create(
            @Valid @RequestBody CreateAccountHttpRequest request
    ) {
        var account = createAccountUseCase.create(
                mapper.toApplication(request)
        );

        return ResponseEntity.status(HttpStatus.CREATED).body(account);
    }

    @GetMapping
    public ResponseEntity<List<AccountResponse>> getAll() {
        return ResponseEntity.ok(
                getAllAccountsUseCase.getAll()
        );
    }

    @GetMapping("/{numeroCuenta}")
    public ResponseEntity<AccountResponse> getByNumber(
            @PathVariable("numeroCuenta") String numeroCuenta
    ) {
        return ResponseEntity.ok(
                getAccountUseCase.getByNumber(numeroCuenta)
        );
    }

    @PutMapping("/{numeroCuenta}")
    public ResponseEntity<AccountResponse> update(
            @PathVariable("numeroCuenta") String numeroCuenta,
            @Valid @RequestBody UpdateAccountHttpRequest request
    ) {
        var account = updateAccountUseCase.update(
                numeroCuenta,
                mapper.toApplication(request)
        );

        return ResponseEntity.ok(account);
    }
}