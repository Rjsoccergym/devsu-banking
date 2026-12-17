package application.port.in;

import application.dto.request.UpdateCustomerRequest;
import application.dto.response.CustomerResponse;

public interface UpdateCustomerUseCase {

    CustomerResponse update(
            Long clienteId,
            UpdateCustomerRequest request
    );

}
