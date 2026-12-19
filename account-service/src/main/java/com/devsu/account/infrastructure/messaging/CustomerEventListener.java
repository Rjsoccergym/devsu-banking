package com.devsu.account.infrastructure.messaging;

import com.devsu.account.application.dto.event.CustomerChangedEvent;
import com.devsu.account.application.port.out.CustomerEventProjectionPort;
import com.devsu.account.infrastructure.configuration.RabbitConfiguration;

import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class CustomerEventListener {

    private final CustomerEventProjectionPort projectionPort;

    public CustomerEventListener(
            CustomerEventProjectionPort projectionPort
    ) {
        this.projectionPort = projectionPort;
    }

    @RabbitListener(
            queues = RabbitConfiguration.CUSTOMER_QUEUE
    )
    public void consume(CustomerChangedEvent event) {

        log.info(
                "Evento recibido: {} - Cliente: {}",
                event.eventId(),
                event.clienteId()
        );

        projectionPort.process(event);

        log.info(
                "Evento procesado correctamente: {}",
                event.eventId()
        );
    }
}
