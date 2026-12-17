package application.port.in;

import application.dto.request.CreateCustomerRequest;
import application.dto.response.CustomerResponse;

public interface CreateCustomerUseCase {

    CustomerResponse create(CreateCustomerRequest request);

}
