package com.devsu.account.infrastructure.persistence.adapter;

import com.devsu.account.application.dto.event.CustomerChangedEvent;
import com.devsu.account.application.port.out.CustomerEventProjectionPort;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Component
public class CustomerEventProjectionAdapter implements CustomerEventProjectionPort {

    private final JdbcTemplate jdbcTemplate;

    public CustomerEventProjectionAdapter(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    @Transactional
    public void process(CustomerChangedEvent event) {

        int inserted = jdbcTemplate.update("""
                INSERT INTO processed_events (event_id, processed_at)
                VALUES (?, ?)
                ON CONFLICT (event_id) DO NOTHING
                """,
                event.eventId(),
                LocalDateTime.now()
        );

        // El evento ya fue procesado anteriormente.
        if (inserted == 0) {
            return;
        }

        jdbcTemplate.update("""
                INSERT INTO clientes_locales (
                    cliente_id,
                    nombre,
                    identificacion,
                    estado,
                    updated_at
                )
                VALUES (?, ?, ?, ?, ?)
                ON CONFLICT (cliente_id)
                DO UPDATE SET
                    nombre = EXCLUDED.nombre,
                    identificacion = EXCLUDED.identificacion,
                    estado = EXCLUDED.estado,
                    updated_at = EXCLUDED.updated_at
                """,
                event.clienteId(),
                event.nombre(),
                event.identificacion(),
                event.estado(),
                event.occurredAt()
        );
    }
}
