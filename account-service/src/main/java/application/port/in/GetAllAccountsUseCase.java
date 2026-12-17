package application.port.in;

import application.dto.response.AccountResponse;

import java.util.List;

public interface GetAllAccountsUseCase {

    List<AccountResponse> getAll();

}
