package com.devsu.account.presentation.controller;

import com.devsu.account.application.dto.request.RegisterTransactionRequest;
import com.devsu.account.application.dto.response.TransactionCorrectionResponse;
import com.devsu.account.application.dto.response.TransactionResponse;
import com.devsu.account.application.dto.response.TransactionReversalResponse;
import com.devsu.account.application.exception.TransactionAlreadyProcessedException;
import com.devsu.account.application.exception.TransactionNotFoundException;
import com.devsu.account.application.port.in.CorrectTransactionUseCase;
import com.devsu.account.application.port.in.GetAccountTransactionsUseCase;
import com.devsu.account.application.port.in.RegisterTransactionUseCase;
import com.devsu.account.application.port.in.ReverseTransactionUseCase;
import com.devsu.account.domain.exception.InsufficientFundsException;
import com.devsu.account.domain.model.TransactionType;
import com.devsu.account.presentation.exception.GlobalExceptionHandler;
import com.devsu.account.presentation.mapper.AccountPresentationMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(TransactionController.class)
@Import({
        GlobalExceptionHandler.class,
        AccountPresentationMapper.class
})
class TransactionControllerWebMvcTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private RegisterTransactionUseCase registerTransactionUseCase;

    @MockitoBean
    private GetAccountTransactionsUseCase getAccountTransactionsUseCase;

    @MockitoBean
    private ReverseTransactionUseCase reverseTransactionUseCase;

    @MockitoBean
    private CorrectTransactionUseCase correctTransactionUseCase;

    @Test
    void shouldReverseTransactionSuccessfully() throws Exception {
        var original = transaction(
                10L, TransactionType.DEPOSITO, "300.00", "2300.00"
        );

        var reversal = transaction(
                11L, TransactionType.RETIRO, "300.00", "2000.00"
        );

        when(reverseTransactionUseCase.reverse(10L))
                .thenReturn(new TransactionReversalResponse(
                        original,
                        reversal
                ));

        mockMvc.perform(post("/movimientos/10/reversion"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.original.movimientoId").value(10))
                .andExpect(jsonPath("$.original.tipo").value("DEPOSITO"))
                .andExpect(jsonPath("$.original.valor").value(300.00))
                .andExpect(jsonPath("$.reversal.movimientoId").value(11))
                .andExpect(jsonPath("$.reversal.tipo").value("RETIRO"))
                .andExpect(jsonPath("$.reversal.valor").value(300.00))
                .andExpect(jsonPath("$.reversal.saldo").value(2000.00));

        verify(reverseTransactionUseCase).reverse(10L);
    }

    @Test
    void shouldCorrectTransactionSuccessfully() throws Exception {
        var original = transaction(
                10L, TransactionType.DEPOSITO, "300.00", "2300.00"
        );

        var reversal = transaction(
                11L, TransactionType.RETIRO, "300.00", "2000.00"
        );

        var correction = transaction(
                12L, TransactionType.DEPOSITO, "500.00", "2500.00"
        );

        when(correctTransactionUseCase.correct(
                eq(10L),
                any(RegisterTransactionRequest.class)
        )).thenReturn(new TransactionCorrectionResponse(
                original,
                reversal,
                correction
        ));

        mockMvc.perform(put("/movimientos/10")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "tipo": "DEPOSITO",
                                    "valor": 500.00
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.original.movimientoId").value(10))
                .andExpect(jsonPath("$.reversal.movimientoId").value(11))
                .andExpect(jsonPath("$.correction.movimientoId").value(12))
                .andExpect(jsonPath("$.correction.tipo").value("DEPOSITO"))
                .andExpect(jsonPath("$.correction.valor").value(500.00))
                .andExpect(jsonPath("$.correction.saldo").value(2500.00));

        verify(correctTransactionUseCase).correct(
                eq(10L),
                any(RegisterTransactionRequest.class)
        );
    }

    @Test
    void shouldReturnNotFoundWhenMovementDoesNotExist() throws Exception {
        when(reverseTransactionUseCase.reverse(999L))
                .thenThrow(new TransactionNotFoundException(999L));

        mockMvc.perform(post("/movimientos/999/reversion"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message")
                        .value("Movimiento no encontrado: 999"))
                .andExpect(jsonPath("$.path")
                        .value("/movimientos/999/reversion"));
    }

    @Test
    void shouldReturnConflictWhenMovementWasAlreadyProcessed() throws Exception {
        when(reverseTransactionUseCase.reverse(10L))
                .thenThrow(new TransactionAlreadyProcessedException(10L));

        mockMvc.perform(post("/movimientos/10/reversion"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409))
                .andExpect(jsonPath("$.message")
                        .value("El movimiento ya fue revertido o corregido: 10"));
    }

    @Test
    void shouldReturnConflictWhenCorrectingProcessedMovement() throws Exception {
        when(correctTransactionUseCase.correct(
                eq(10L),
                any(RegisterTransactionRequest.class)
        )).thenThrow(new TransactionAlreadyProcessedException(10L));

        mockMvc.perform(put("/movimientos/10")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "tipo": "DEPOSITO",
                                    "valor": 500.00
                                }
                                """))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409))
                .andExpect(jsonPath("$.message")
                        .value("El movimiento ya fue revertido o corregido: 10"));
    }

    @Test
    void shouldReturnBadRequestWhenReversalHasInsufficientFunds() throws Exception {
        when(reverseTransactionUseCase.reverse(10L))
                .thenThrow(new InsufficientFundsException());

        mockMvc.perform(post("/movimientos/10/reversion"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message")
                        .value("Saldo no disponible"));
    }

    @Test
    void shouldRejectInvalidCorrectionRequest() throws Exception {
        mockMvc.perform(put("/movimientos/10")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "tipo": "DEPOSITO",
                                    "valor": 0
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message")
                        .value("Error de validación de los datos enviados"))
                .andExpect(jsonPath("$.details.valor")
                        .value("El valor de la transacción debe ser mayor que cero"));
    }

    private TransactionResponse transaction(
            Long id,
            TransactionType type,
            String value,
            String balance
    ) {
        return new TransactionResponse(
                id,
                "478758",
                LocalDateTime.of(2026, 12, 21, 10, 0),
                type,
                new BigDecimal(value),
                new BigDecimal(balance)
        );
    }
}
