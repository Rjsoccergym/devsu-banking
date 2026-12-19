package com.devsu.account.application.port.out;

import java.util.Optional;

public interface CustomerQueryPort {

    Optional<CustomerData> findById(Long clienteId);

    record CustomerData(
            Long clienteId,
            String nombre,
            String identificacion,
            boolean estado
    ) {
    }

}
