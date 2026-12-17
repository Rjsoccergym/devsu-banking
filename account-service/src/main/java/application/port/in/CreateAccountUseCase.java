package application.port.in;

import application.dto.request.CreateAccountRequest;
import application.dto.response.AccountResponse;

public interface CreateAccountUseCase {

    AccountResponse create(CreateAccountRequest request);

}
