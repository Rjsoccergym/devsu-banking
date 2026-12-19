package com.devsu.account.application.port.in;

import com.devsu.account.application.dto.request.RegisterMovementRequest;
import com.devsu.account.application.dto.response.MovementResponse;

public interface RegisterMovementUseCase {

    MovementResponse register(
            String numeroCuenta,
            RegisterMovementRequest request
    );

}
