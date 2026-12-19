package com.devsu.customer.application.port.in;

import com.devsu.customer.application.dto.response.CustomerResponse;

public interface GetCustomerUseCase {

    CustomerResponse getById(Long clienteId);

}
