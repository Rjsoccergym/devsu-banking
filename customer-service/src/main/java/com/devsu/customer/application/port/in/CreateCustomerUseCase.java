package com.devsu.customer.application.port.in;

import com.devsu.customer.application.dto.request.CreateCustomerRequest;
import com.devsu.customer.application.dto.response.CustomerResponse;

public interface CreateCustomerUseCase {

    CustomerResponse create(CreateCustomerRequest request);

}
