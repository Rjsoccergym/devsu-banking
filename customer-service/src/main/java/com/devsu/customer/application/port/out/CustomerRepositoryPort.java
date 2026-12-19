package com.devsu.customer.application.port.out;

import com.devsu.customer.domain.model.Customer;

import java.util.List;
import java.util.Optional;

public interface CustomerRepositoryPort {

    Customer save(Customer customer);

    Optional<Customer> findById(Long clienteId);

    List<Customer> findAll();

    boolean existsByIdentificacion(String identificacion);

    boolean existsByIdentificacionAndClienteIdNot(
            String identificacion,
            Long clienteId
    );

}
