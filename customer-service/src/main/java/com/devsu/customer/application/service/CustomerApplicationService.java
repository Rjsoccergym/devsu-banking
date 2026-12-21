package com.devsu.customer.application.service;

import com.devsu.customer.domain.model.Customer;

import com.devsu.customer.application.dto.request.CreateCustomerRequest;
import com.devsu.customer.application.dto.request.UpdateCustomerRequest;
import com.devsu.customer.application.dto.response.CustomerResponse;
import com.devsu.customer.application.exception.CustomerNotFoundException;
import com.devsu.customer.application.exception.DuplicateIdentificationException;

import com.devsu.customer.application.port.in.CreateCustomerUseCase;
import com.devsu.customer.application.port.in.GetAllCustomersUseCase;
import com.devsu.customer.application.port.in.GetCustomerUseCase;
import com.devsu.customer.application.port.in.UpdateCustomerUseCase;
import com.devsu.customer.application.port.in.DeactivateCustomerUseCase;
import com.devsu.customer.application.port.out.CustomerRepositoryPort;
import com.devsu.customer.application.port.out.PasswordHasherPort;
import com.devsu.customer.application.port.out.CustomerTransactionPort;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CustomerApplicationService implements
        CreateCustomerUseCase,
        GetCustomerUseCase,
        GetAllCustomersUseCase,
        UpdateCustomerUseCase,
        DeactivateCustomerUseCase {

    private final CustomerRepositoryPort customerRepository;
    private final PasswordHasherPort passwordHasher;
    private final CustomerTransactionPort customerTransaction;

    public CustomerApplicationService(
            CustomerRepositoryPort customerRepository,
            PasswordHasherPort passwordHasher,
            CustomerTransactionPort customerTransaction
    ) {
        this.customerRepository = customerRepository;
        this.passwordHasher = passwordHasher;
        this.customerTransaction = customerTransaction;
    }

    @Override
    public CustomerResponse create(CreateCustomerRequest request) {

        validateIdentification(request.identificacion());

        String passwordHash = passwordHasher.hash(request.password());

        Customer customer = new Customer(
                null,
                request.nombre(),
                request.genero(),
                request.edad(),
                request.identificacion(),
                request.direccion(),
                request.telefono(),
                passwordHash,
                request.estado()
        );

        Customer savedCustomer = customerTransaction.saveWithEvent(
                customer,
                "CUSTOMER_CREATED"
        );

        return toResponse(savedCustomer);
    }

    @Override
    public CustomerResponse getById(Long clienteId) {
        Customer customer = findCustomer(clienteId);

        return toResponse(customer);
    }

    @Override
    public List<CustomerResponse> getAll() {
        return customerRepository.findAll()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Override
    public CustomerResponse update(
            Long clienteId,
            UpdateCustomerRequest request
    ) {
        Customer customer = findCustomer(clienteId);

        validateIdentificationForUpdate(
                request.identificacion(),
                clienteId
        );

        customer.actualizarDatos(
                request.nombre(),
                request.genero(),
                request.edad(),
                request.identificacion(),
                request.direccion(),
                request.telefono()
        );

        if (request.estado()) {
            customer.activar();
        } else {
            customer.desactivar();
        }

        String eventType = customer.isEstado()
                ? "CUSTOMER_UPDATED"
                : "CUSTOMER_DEACTIVATED";

        Customer updatedCustomer = customerTransaction.saveWithEvent(
                customer,
                eventType
        );

        return toResponse(updatedCustomer);
    }

    @Override
    public void deactivate(Long clienteId) {
        Customer customer = findCustomer(clienteId);

        customer.desactivar();

        customerTransaction.saveWithEvent(
                customer,
                "CUSTOMER_DEACTIVATED"
        );
    }

    private Customer findCustomer(Long clienteId) {
        return customerRepository.findById(clienteId)
                .orElseThrow(() ->
                        new CustomerNotFoundException(clienteId)
                );
    }

    private void validateIdentification(String identificacion) {
        if (identificacion != null
                && customerRepository.existsByIdentificacion(identificacion)) {
            throw new DuplicateIdentificationException(identificacion);
        }
    }

    private void validateIdentificationForUpdate(
            String identificacion,
            Long clienteId
    ) {
        if (identificacion != null
                && customerRepository.existsByIdentificacionAndClienteIdNot(
                identificacion,
                clienteId
        )) {
            throw new DuplicateIdentificationException(identificacion);
        }
    }

    private CustomerResponse toResponse(Customer customer) {
        return new CustomerResponse(
                customer.getClienteId(),
                customer.getNombre(),
                customer.getGenero(),
                customer.getEdad(),
                customer.getIdentificacion(),
                customer.getDireccion(),
                customer.getTelefono(),
                customer.isEstado()
        );
    }
}
