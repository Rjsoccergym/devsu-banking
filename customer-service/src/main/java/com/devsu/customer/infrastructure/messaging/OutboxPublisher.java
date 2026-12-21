package com.devsu.customer.infrastructure.messaging;

import lombok.extern.slf4j.Slf4j;

import com.devsu.customer.infrastructure.configuration.RabbitConfiguration;
import com.devsu.customer.infrastructure.persistence.entity.OutboxEventEntity;
import com.devsu.customer.infrastructure.persistence.repository.OutboxJpaRepository;
import org.springframework.amqp.core.ReturnedMessage;
import org.springframework.amqp.rabbit.connection.CorrelationData;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.concurrent.TimeUnit;

@Slf4j
@Component
public class OutboxPublisher {

    private static final int CONFIRM_TIMEOUT_SECONDS = 5;

    private final OutboxJpaRepository outboxRepository;
    private final RabbitTemplate rabbitTemplate;

    public OutboxPublisher(
            OutboxJpaRepository outboxRepository,
            RabbitTemplate rabbitTemplate
    ) {
        this.outboxRepository = outboxRepository;
        this.rabbitTemplate = rabbitTemplate;
    }

    @Scheduled(fixedDelay = 5000)
    @Transactional
    public void publishPendingEvents() {

        List<OutboxEventEntity> pendingEvents =
                outboxRepository.findTop50ByPublishedAtIsNullOrderByCreatedAtAsc();

        for (OutboxEventEntity event : pendingEvents) {

            try {
                CorrelationData correlationData =
                        new CorrelationData(event.getEventId().toString());

                rabbitTemplate.convertAndSend(
                        RabbitConfiguration.CUSTOMER_EXCHANGE,
                        RabbitConfiguration.CUSTOMER_ROUTING_KEY,
                        event.getPayload(),
                        message -> {
                            message.getMessageProperties()
                                    .setMessageId(event.getEventId().toString());

                            message.getMessageProperties()
                                    .setContentType("application/json");

                            message.getMessageProperties()
                                    .setDeliveryMode(
                                            org.springframework.amqp.core.MessageDeliveryMode.PERSISTENT
                                    );

                            return message;
                        },
                        correlationData
                );

                CorrelationData.Confirm confirm =
                        correlationData.getFuture().get(
                                CONFIRM_TIMEOUT_SECONDS,
                                TimeUnit.SECONDS
                        );

                if (!confirm.isAck()) {
                    throw new IllegalStateException(
                            "RabbitMQ rechazó el evento: " + confirm.getReason()
                    );
                }

                ReturnedMessage returnedMessage =
                        correlationData.getReturned();

                if (returnedMessage != null) {
                    throw new IllegalStateException(
                            "RabbitMQ no pudo enrutar el evento. "
                                    + "Código: " + returnedMessage.getReplyCode()
                                    + ", motivo: " + returnedMessage.getReplyText()
                                    + ", exchange: " + returnedMessage.getExchange()
                                    + ", routing key: " + returnedMessage.getRoutingKey()
                    );
                }

                event.markAsPublished(LocalDateTime.now());

                log.info(
                        "Evento publicado y enrutado correctamente. ID: {}",
                        event.getEventId()
                );

            } catch (InterruptedException exception) {

                Thread.currentThread().interrupt();

                log.warn(
                        "Publicación interrumpida. Se conserva el evento pendiente: {}",
                        event.getEventId()
                );

                break;

            } catch (Exception exception) {

                event.incrementAttempts();

                log.error(
                        "Error publicando evento {}. Intento número {}",
                        event.getEventId(),
                        event.getAttempts(),
                        exception
                );
            }
        }
    }
}