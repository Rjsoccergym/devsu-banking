package application.port.in;

import application.dto.request.RegisterMovementRequest;
import application.dto.response.MovementResponse;

public interface RegisterMovementUseCase {

    MovementResponse register(
            String numeroCuenta,
            RegisterMovementRequest request
    );

}
