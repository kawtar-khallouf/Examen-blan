package org.sid.customerqueryservice.projections;

import org.axonframework.eventhandling.EventHandler;
import org.axonframework.config.ProcessingGroup;

import org.sid.customercommandservice.events.CustomerCreatedEvent;
import org.sid.customerqueryservice.entities.Customer;
import org.sid.customerqueryservice.repositories.CustomerRepository;

import org.springframework.stereotype.Component;

@Component
@ProcessingGroup("customer-projection")
public class CustomerProjection {

    private final CustomerRepository repository;

    public CustomerProjection(CustomerRepository repository) {
        this.repository = repository;
    }

    @EventHandler
    public void on(CustomerCreatedEvent event) {

        if (!repository.existsById(event.id())) {

            Customer customer = new Customer(
                    event.id(),
                    event.nom(),
                    event.adresse(),
                    event.email(),
                    event.telephone()
            );

            repository.save(customer);
            System.out.println(
                    "Customer projection saved: " + event.id()
            );
        }
    }
}