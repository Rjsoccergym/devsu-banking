package com.devsu.customer.application.port.out;

import com.devsu.customer.application.dto.event.CustomerChangedEvent;

public interface CustomerEventPublisherPort {

    void publish(CustomerChangedEvent event);

}
