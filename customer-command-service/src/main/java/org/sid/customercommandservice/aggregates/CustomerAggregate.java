
package org.sid.customercommandservice.aggregates;

import org.axonframework.commandhandling.CommandHandler;
import org.axonframework.eventsourcing.EventSourcingHandler;
import org.axonframework.modelling.command.AggregateIdentifier;
import org.axonframework.modelling.command.AggregateLifecycle;
import org.axonframework.spring.stereotype.Aggregate;

import org.sid.customercommandservice.commands.CreateCustomerCommand;
import org.sid.customercommandservice.events.CustomerCreatedEvent;

@Aggregate
public class CustomerAggregate {

    @AggregateIdentifier
    private String id;

    private String nom;
    private String adresse;
    private String email;
    private String telephone;

    protected CustomerAggregate() {
    }

    @CommandHandler
    public CustomerAggregate(CreateCustomerCommand command) {

        if (command.id().isBlank()) {
            throw new IllegalArgumentException(
                    "L'identifiant du client est obligatoire"
            );
        }

        if (command.nom().isBlank()) {
            throw new IllegalArgumentException(
                    "Le nom du client est obligatoire"
            );
        }

        if (command.email().isBlank()) {
            throw new IllegalArgumentException(
                    "L'email du client est obligatoire"
            );
        }

        AggregateLifecycle.apply(
                new CustomerCreatedEvent(
                        command.id(),
                        command.nom(),
                        command.adresse(),
                        command.email(),
                        command.telephone()
                )
        );
    }

    @EventSourcingHandler
    public void on(CustomerCreatedEvent event) {
        this.id = event.id();
        this.nom = event.nom();
        this.adresse = event.adresse();
        this.email = event.email();
        this.telephone = event.telephone();
    }
}
