package application.port.in;

import application.dto.response.CustomerResponse;

import java.util.List;

public interface GetAllCustomersUseCase {

    List<CustomerResponse> getAll();

}
