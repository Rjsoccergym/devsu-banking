package com.devsu.customer.infrastructure.persistence.mapper;

import com.devsu.customer.domain.model.Customer;
import com.devsu.customer.infrastructure.persistence.entity.CustomerEntity;
import org.springframework.stereotype.Component;

@Component
public class CustomerMapper {

    public CustomerEntity toEntity(Customer customer) {
        return new CustomerEntity(
                customer.getClienteId(),
                customer.getNombre(),
                customer.getGenero(),
                customer.getEdad(),
                customer.getIdentificacion(),
                customer.getDireccion(),
                customer.getTelefono(),
                customer.getPasswordHash(),
                customer.isEstado()
        );
    }

    public Customer toDomain(CustomerEntity entity) {
        return new Customer(
                entity.getClienteId(),
                entity.getNombre(),
                entity.getGenero(),
                entity.getEdad(),
                entity.getIdentificacion(),
                entity.getDireccion(),
                entity.getTelefono(),
                entity.getPasswordHash(),
                entity.isEstado()
        );
    }

}
