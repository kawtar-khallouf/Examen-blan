package org.sid.inventorycommandservice.aggregates;

import java.math.BigDecimal;

import org.axonframework.commandhandling.CommandHandler;
import org.axonframework.eventsourcing.EventSourcingHandler;
import org.axonframework.modelling.command.AggregateIdentifier;
import org.axonframework.modelling.command.AggregateLifecycle;
import org.axonframework.spring.stereotype.Aggregate;

import org.sid.inventorycommandservice.commands.CreateProductCommand;
import org.sid.inventorycommandservice.events.ProductCreatedEvent;
import org.sid.inventorycommandservice.enums.ProductState;

@Aggregate
public class ProductAggregate {

    @AggregateIdentifier
    private String id;

    private String nom;
    private String categoryId;
    private BigDecimal prix;
    private int quantiteStock;
    private ProductState etat;

    protected ProductAggregate() {}

    @CommandHandler
    public ProductAggregate(CreateProductCommand command) {

        if (command.id() == null || command.id().isBlank()) {
            throw new IllegalArgumentException(
                    "Identifiant produit obligatoire");
        }

        if (command.nom() == null || command.nom().isBlank()) {
            throw new IllegalArgumentException(
                    "Nom produit obligatoire");
        }

        if (command.categoryId() == null ||
                command.categoryId().isBlank()) {
            throw new IllegalArgumentException(
                    "Categorie obligatoire");
        }

        if (command.prix() == null ||
                command.prix().compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException(
                    "Prix invalide");
        }

        if (command.quantiteStock() < 0) {
            throw new IllegalArgumentException(
                    "Stock negatif interdit");
        }

        if (command.etat() == null) {
            throw new IllegalArgumentException(
                    "Etat obligatoire");
        }

        AggregateLifecycle.apply(
                new ProductCreatedEvent(
                        command.id(),
                        command.nom(),
                        command.categoryId(),
                        command.prix(),
                        command.quantiteStock(),
                        command.etat()
                )
        );
    }

    @EventSourcingHandler
    public void on(ProductCreatedEvent event) {
        this.id = event.id();
        this.nom = event.nom();
        this.categoryId = event.categoryId();
        this.prix = event.prix();
        this.quantiteStock = event.quantiteStock();
        this.etat = event.etat();
    }
}