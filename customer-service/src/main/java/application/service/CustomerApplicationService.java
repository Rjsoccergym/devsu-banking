package application.service;

import domain.model.Customer;

import application.dto.event.CustomerChangedEvent;
import application.dto.request.CreateCustomerRequest;
import application.dto.request.UpdateCustomerRequest;
import application.dto.response.CustomerResponse;
import application.exception.CustomerNotFoundException;
import application.exception.DuplicateIdentificationException;

import application.port.in.CreateCustomerUseCase;
import application.port.in.GetAllCustomersUseCase;
import application.port.in.GetCustomerUseCase;
import application.port.in.UpdateCustomerUseCase;
import application.port.in.DeactivateCustomerUseCase;
import application.port.out.CustomerEventPublisherPort;
import application.port.out.CustomerRepositoryPort;
import application.port.out.PasswordHasherPort;

import java.time.LocalDateTime;
import java.util.List;

public class CustomerApplicationService implements
        CreateCustomerUseCase,
        GetCustomerUseCase,
        GetAllCustomersUseCase,
        UpdateCustomerUseCase,
        DeactivateCustomerUseCase {

    private final CustomerRepositoryPort customerRepository;
    private final PasswordHasherPort passwordHasher;
    private final CustomerEventPublisherPort eventPublisher;

    public CustomerApplicationService(
            CustomerRepositoryPort customerRepository,
            PasswordHasherPort passwordHasher,
            CustomerEventPublisherPort eventPublisher
    ) {
        this.customerRepository = customerRepository;
        this.passwordHasher = passwordHasher;
        this.eventPublisher = eventPublisher;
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

        Customer savedCustomer = customerRepository.save(customer);

        publishCustomerEvent(savedCustomer);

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

        Customer updatedCustomer = customerRepository.save(customer);

        publishCustomerEvent(updatedCustomer);

        return toResponse(updatedCustomer);
    }

    @Override
    public void deactivate(Long clienteId) {
        Customer customer = findCustomer(clienteId);

        customer.desactivar();

        Customer updatedCustomer = customerRepository.save(customer);

        publishCustomerEvent(updatedCustomer);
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

    private void publishCustomerEvent(Customer customer) {
        eventPublisher.publish(
                new CustomerChangedEvent(
                        customer.getClienteId(),
                        customer.getNombre(),
                        customer.getIdentificacion(),
                        customer.isEstado(),
                        LocalDateTime.now()
                )
        );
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
