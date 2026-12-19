package com.devsu.customer.infrastructure.messaging;

import lombok.extern.slf4j.Slf4j;

import com.devsu.customer.infrastructure.configuration.RabbitConfiguration;
import com.devsu.customer.infrastructure.persistence.entity.OutboxEventEntity;
import com.devsu.customer.infrastructure.persistence.repository.OutboxJpaRepository;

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
                                    .setContentType("com/devsu/customer/json");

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

                event.markAsPublished(LocalDateTime.now());

                log.info(
                        "Evento publicado correctamente. ID: {}",
                        event.getEventId()
                );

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