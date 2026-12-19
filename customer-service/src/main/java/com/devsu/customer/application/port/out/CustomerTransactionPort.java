package com.devsu.customer.application.port.out;

import com.devsu.customer.domain.model.Customer;

public interface CustomerTransactionPort {

    Customer saveWithEvent(
            Customer customer,
            String eventType
    );

}