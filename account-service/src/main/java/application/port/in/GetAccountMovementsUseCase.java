package application.port.in;

import application.dto.response.MovementResponse;

import java.util.List;

public interface GetAccountMovementsUseCase {

    List<MovementResponse> getByAccount(String numeroCuenta);

}
