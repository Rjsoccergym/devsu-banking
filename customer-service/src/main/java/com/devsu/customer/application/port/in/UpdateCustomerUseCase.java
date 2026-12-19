package com.devsu.customer.application.port.in;

import com.devsu.customer.application.dto.request.UpdateCustomerRequest;
import com.devsu.customer.application.dto.response.CustomerResponse;

public interface UpdateCustomerUseCase {

    CustomerResponse update(
            Long clienteId,
            UpdateCustomerRequest request
    );

}
