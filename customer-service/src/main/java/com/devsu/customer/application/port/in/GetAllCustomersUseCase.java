package com.devsu.customer.application.port.in;

import com.devsu.customer.application.dto.response.CustomerResponse;

import java.util.List;

public interface GetAllCustomersUseCase {

    List<CustomerResponse> getAll();

}
