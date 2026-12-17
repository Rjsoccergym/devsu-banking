package application.dto.event;

import java.time.LocalDateTime;

public record CustomerChangedEvent(
        Long clienteId,
        String nombre,
        String identificacion,
        boolean estado,
        LocalDateTime occurredAt
) {
}
