package com.devsu.customer.presentation.mapper;

import com.devsu.customer.application.dto.request.CreateCustomerRequest;
import com.devsu.customer.application.dto.request.UpdateCustomerRequest;
import com.devsu.customer.presentation.dto.request.CreateCustomerHttpRequest;
import com.devsu.customer.presentation.dto.request.UpdateCustomerHttpRequest;
import org.springframework.stereotype.Component;

@Component
public class CustomerPresentationMapper {

    public CreateCustomerRequest toCreateRequest(
            CreateCustomerHttpRequest request
    ) {
        return new CreateCustomerRequest(
                request.nombre(),
                request.genero(),
                request.edad(),
                request.identificacion(),
                request.direccion(),
                request.telefono(),
                request.password(),
                request.estado()
        );
    }

    public UpdateCustomerRequest toUpdateRequest(
            UpdateCustomerHttpRequest request
    ) {
        return new UpdateCustomerRequest(
                request.nombre(),
                request.genero(),
                request.edad(),
                request.identificacion(),
                request.direccion(),
                request.telefono(),
                request.estado()
        );
    }

}