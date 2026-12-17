package application.port.out;

import application.dto.event.CustomerChangedEvent;

public interface CustomerEventPublisherPort {

    void publish(CustomerChangedEvent event);

}
