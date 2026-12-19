package com.devsu.account.application.port.in;

import com.devsu.account.application.dto.response.MovementResponse;

import java.util.List;

public interface GetAccountMovementsUseCase {

    List<MovementResponse> getByAccount(String numeroCuenta);

}
