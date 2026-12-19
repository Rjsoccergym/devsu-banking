package com.devsu.customer.infrastructure.persistence.adapter;

import com.devsu.customer.application.dto.event.CustomerChangedEvent;
import com.devsu.customer.application.port.out.CustomerTransactionPort;
import com.devsu.customer.domain.model.Customer;
import com.devsu.customer.infrastructure.persistence.entity.CustomerEntity;
import com.devsu.customer.infrastructure.persistence.entity.OutboxEventEntity;
import com.devsu.customer.infrastructure.persistence.mapper.CustomerMapper;
import com.devsu.customer.infrastructure.persistence.repository.CustomerJpaRepository;
import com.devsu.customer.infrastructure.persistence.repository.OutboxJpaRepository;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;

@Component
public class CustomerTransactionAdapter
        implements CustomerTransactionPort {

    private final CustomerJpaRepository customerJpaRepository;
    private final OutboxJpaRepository outboxJpaRepository;
    private final CustomerMapper customerMapper;
    private final ObjectMapper objectMapper;

    public CustomerTransactionAdapter(
            CustomerJpaRepository customerJpaRepository,
            OutboxJpaRepository outboxJpaRepository,
            CustomerMapper customerMapper,
            ObjectMapper objectMapper
    ) {
        this.customerJpaRepository = customerJpaRepository;
        this.outboxJpaRepository = outboxJpaRepository;
        this.customerMapper = customerMapper;
        this.objectMapper = objectMapper;
    }

    @Override
    @Transactional
    public Customer saveWithEvent(
            Customer customer,
            String eventType
    ) {
        CustomerEntity entity = customerMapper.toEntity(customer);

        CustomerEntity savedEntity = customerJpaRepository.save(entity);

        Customer savedCustomer = customerMapper.toDomain(savedEntity);

        CustomerChangedEvent event = new CustomerChangedEvent(
                UUID.randomUUID(),
                eventType,
                savedCustomer.getClienteId(),
                savedCustomer.getNombre(),
                savedCustomer.getIdentificacion(),
                savedCustomer.isEstado(),
                LocalDateTime.now()
        );

        try {
            String payload = objectMapper.writeValueAsString(event);

            OutboxEventEntity outboxEvent = new OutboxEventEntity(
                    event.eventId(),
                    "CUSTOMER",
                    event.clienteId().toString(),
                    event.eventType(),
                    payload,
                    event.occurredAt()
            );

            outboxJpaRepository.save(outboxEvent);

        } catch (JsonProcessingException exception) {
            throw new IllegalStateException(
                    "Error serializando evento de cliente",
                    exception
            );
        }

        return savedCustomer;
    }
}