package com.devsu.customer.application.dto.event;

import java.time.LocalDateTime;
import java.util.UUID;

public record CustomerChangedEvent(
        UUID eventId,
        String eventType,
        Long clienteId,
        String nombre,
        String identificacion,
        boolean estado,
        LocalDateTime occurredAt
) {
}
