package com.devsu.account.infrastructure.persistence.adapter;

import com.devsu.account.application.port.out.CustomerQueryPort;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
public class CustomerQueryAdapter implements CustomerQueryPort {

    private final JdbcTemplate jdbcTemplate;

    public CustomerQueryAdapter(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public Optional<CustomerData> findById(Long clienteId) {

        String sql = """
                SELECT cliente_id, nombre, identificacion, estado
                FROM clientes_locales
                WHERE cliente_id = ?
                """;

        return jdbcTemplate.query(
                sql,
                (resultSet, rowNum) -> new CustomerData(
                        resultSet.getLong("cliente_id"),
                        resultSet.getString("nombre"),
                        resultSet.getString("identificacion"),
                        resultSet.getBoolean("estado")
                ),
                clienteId
        ).stream().findFirst();
    }
}