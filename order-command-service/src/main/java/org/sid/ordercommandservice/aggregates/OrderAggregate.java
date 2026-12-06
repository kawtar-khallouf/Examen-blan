package org.sid.ordercommandservice.aggregates;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import org.axonframework.commandhandling.CommandHandler;
import org.axonframework.eventsourcing.EventSourcingHandler;
import org.axonframework.modelling.command.AggregateIdentifier;
import org.axonframework.modelling.command.AggregateLifecycle;
import org.axonframework.spring.stereotype.Aggregate;

import org.sid.ordercommandservice.commands.CreateOrderCommand;
import org.sid.ordercommandservice.events.OrderCreatedEvent;
import org.sid.ordercommandservice.enums.OrderStatus;
import org.sid.ordercommandservice.models.OrderLine;

@Aggregate
public class OrderAggregate {

    @AggregateIdentifier
    private String id;

    private String customerId;
    private LocalDateTime dateCommande;
    private LocalDateTime dateLivraison;
    private String adresseLivraison;
    private OrderStatus statut;
    private List<OrderLine> lignes;

    protected OrderAggregate() {}

    @CommandHandler
    public OrderAggregate(CreateOrderCommand command) {

        if (command.id() == null || command.id().isBlank()) {
            throw new IllegalArgumentException("ID obligatoire");
        }

        if (command.customerId() == null ||
                command.customerId().isBlank()) {
            throw new IllegalArgumentException("Client obligatoire");
        }

        if (command.adresseLivraison() == null ||
                command.adresseLivraison().isBlank()) {
            throw new IllegalArgumentException("Adresse obligatoire");
        }

        if (command.lignes() == null || command.lignes().isEmpty()) {
            throw new IllegalArgumentException("Commande sans produit");
        }

        for (OrderLine ligne : command.lignes()) {
            if (ligne == null || ligne.id() == null ||
                    ligne.id().isBlank() ||
                    ligne.productId() == null ||
                    ligne.productId().isBlank() ||
                    ligne.quantite() <= 0 ||
                    ligne.prixUnitaire() == null ||
                    ligne.prixUnitaire().compareTo(BigDecimal.ZERO) < 0 ||
                    ligne.remise() == null ||
                    ligne.remise().compareTo(BigDecimal.ZERO) < 0 ||
                    ligne.remise().compareTo(
                        ligne.prixUnitaire().multiply(
                            BigDecimal.valueOf(ligne.quantite())
                        )
                    ) > 0) {
                throw new IllegalArgumentException(
                    "Ligne de commande invalide"
                );
            }
        }

        String maintenant = LocalDateTime.now().toString();

        if (command.dateLivraison() != null &&
                !command.dateLivraison().isBlank()) {
            LocalDateTime.parse(command.dateLivraison());
        }

        AggregateLifecycle.apply(new OrderCreatedEvent(
                command.id(),
                command.customerId(),
                maintenant,
                command.dateLivraison(),
                command.adresseLivraison(),
                OrderStatus.CREE,
                new ArrayList<>(command.lignes())
        ));
    }

    @EventSourcingHandler
    public void on(OrderCreatedEvent event) {
        this.id = event.id();
        this.customerId = event.customerId();
        this.dateCommande = LocalDateTime.parse(event.dateCommande());
        this.dateLivraison = event.dateLivraison() == null ||
                event.dateLivraison().isBlank()
                ? null : LocalDateTime.parse(event.dateLivraison());
        this.adresseLivraison = event.adresseLivraison();
        this.statut = event.statut();
        this.lignes = new ArrayList<>(event.lignes());
    }
}