package application.port.in;

import application.dto.request.UpdateAccountRequest;
import application.dto.response.AccountResponse;

public interface UpdateAccountUseCase {

    AccountResponse update(
            String numeroCuenta,
            UpdateAccountRequest request
    );

}
