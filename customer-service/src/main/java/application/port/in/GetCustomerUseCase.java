package application.port.in;

import application.dto.response.CustomerResponse;

public interface GetCustomerUseCase {

    CustomerResponse getById(Long clienteId);

}
