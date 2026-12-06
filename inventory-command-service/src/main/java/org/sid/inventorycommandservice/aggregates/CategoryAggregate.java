package org.sid.inventorycommandservice.aggregates;

import org.axonframework.commandhandling.CommandHandler;
import org.axonframework.eventsourcing.EventSourcingHandler;
import org.axonframework.modelling.command.AggregateIdentifier;
import org.axonframework.modelling.command.AggregateLifecycle;
import org.axonframework.spring.stereotype.Aggregate;

import org.sid.inventorycommandservice.commands.CreateCategoryCommand;
import org.sid.inventorycommandservice.events.CategoryCreatedEvent;

@Aggregate
public class CategoryAggregate {

    @AggregateIdentifier
    private String id;

    private String nom;
    private String description;

    protected CategoryAggregate() {}

    @CommandHandler
    public CategoryAggregate(CreateCategoryCommand command) {

        if (command.id() == null || command.id().isBlank()) {
            throw new IllegalArgumentException(
                "Identifiant obligatoire");
        }

        if (command.nom() == null || command.nom().isBlank()) {
            throw new IllegalArgumentException(
                "Nom de categorie obligatoire");
        }

        AggregateLifecycle.apply(
            new CategoryCreatedEvent(
                command.id(),
                command.nom(),
                command.description()
            )
        );
    }

    @EventSourcingHandler
    public void on(CategoryCreatedEvent event) {
        this.id = event.id();
        this.nom = event.nom();
        this.description = event.description();
    }
}