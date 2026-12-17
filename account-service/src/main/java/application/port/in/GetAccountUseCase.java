package application.port.in;

import application.dto.response.AccountResponse;

public interface GetAccountUseCase {

    AccountResponse getByNumber(String numeroCuenta);

}
