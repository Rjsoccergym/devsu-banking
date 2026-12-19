package com.devsu.account.application.port.out;

import com.devsu.account.application.dto.event.CustomerChangedEvent;

public interface CustomerEventProjectionPort {

    void process(CustomerChangedEvent event);

}