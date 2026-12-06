package org.sid.orderqueryservice.projections;

import org.axonframework.eventhandling.EventHandler;
import org.axonframework.config.ProcessingGroup;
import org.sid.ordercommandservice.events.OrderCreatedEvent;
import org.sid.ordercommandservice.models.OrderLine;
import org.sid.orderqueryservice.entities.*;
import org.sid.orderqueryservice.repositories.OrderRepository;

import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Component
@ProcessingGroup("order-projection")
public class OrderProjection {

    private final OrderRepository repository;

    public OrderProjection(OrderRepository repository) {
        this.repository = repository;
    }

    @EventHandler
    public void on(OrderCreatedEvent event) {

        if (repository.existsById(event.id())) {
            return;
        }

        OrderEntity order = new OrderEntity();
        order.setId(event.id());
        order.setCustomerId(event.customerId());
        order.setDateCommande(LocalDateTime.parse(event.dateCommande()));

        if (event.dateLivraison() != null &&
                !event.dateLivraison().isBlank()) {
            order.setDateLivraison(LocalDateTime.parse(event.dateLivraison()));
        }

        order.setAdresseLivraison(event.adresseLivraison());
        order.setStatut(event.statut());

        BigDecimal total = BigDecimal.ZERO;
        List<OrderLineEntity> lignes = new ArrayList<>();

        for (OrderLine l : event.lignes()) {
            lignes.add(new OrderLineEntity(
                l.id(),
                l.productId(),
                l.quantite(),
                l.prixUnitaire(),
                l.remise()
            ));

            total = total.add(
                l.prixUnitaire()
                    .multiply(BigDecimal.valueOf(l.quantite()))
                    .subtract(l.remise())
            );
        }

        order.setTotal(total);
        order.setLignes(lignes);

        repository.save(order);
        System.out.println("Order projection saved: " + event.id());
    }
}