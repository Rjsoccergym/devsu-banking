package com.devsu.customer.infrastructure.persistence.adapter;


import com.devsu.customer.domain.model.Customer;

import com.devsu.customer.application.port.out.CustomerRepositoryPort;

import com.devsu.customer.infrastructure.persistence.entity.CustomerEntity;
import com.devsu.customer.infrastructure.persistence.mapper.CustomerMapper;
import com.devsu.customer.infrastructure.persistence.repository.CustomerJpaRepository;

import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

@Component
public class CustomerAdapter implements CustomerRepositoryPort {

    private final CustomerJpaRepository repository;
    private final CustomerMapper mapper;

    public CustomerAdapter(
            CustomerJpaRepository repository, CustomerMapper mapper) {
        this.repository = repository;
        this.mapper = mapper;
    }

    @Override
    public Customer save(Customer customer) {
        CustomerEntity entity = mapper.toEntity(customer);
        CustomerEntity saved = repository.save(entity);
        return mapper.toDomain(saved);
    }

    @Override
    public Optional<Customer> findById(Long clienteId) {
        return repository.findById(clienteId)
                .map(mapper::toDomain);
    }

    @Override
    public List<Customer> findAll() {
        return repository.findAll()
                .stream()
                .map(mapper::toDomain)
                .toList();
    }

    @Override
    public boolean existsByIdentificacion(String identificacion) {
        return repository.existsByIdentificacion(identificacion);
    }

    @Override
    public boolean existsByIdentificacionAndClienteIdNot(
            String identificacion,
            Long clienteId) {

        return repository.existsByIdentificacionAndClienteIdNot(
                identificacion,
                clienteId
        );
    }

}
