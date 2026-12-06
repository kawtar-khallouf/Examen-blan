package org.sid.inventoryqueryservice.projections;

import org.axonframework.eventhandling.EventHandler;
import org.axonframework.config.ProcessingGroup;
import org.springframework.stereotype.Component;

import org.sid.inventorycommandservice.events.*;
import org.sid.inventoryqueryservice.entities.*;
import org.sid.inventoryqueryservice.repositories.*;

@Component
@ProcessingGroup("inventory-projection")
public class InventoryProjection {

    private final CategoryRepository categories;
    private final ProductRepository products;

    public InventoryProjection(CategoryRepository categories,
                               ProductRepository products) {
        this.categories = categories;
        this.products = products;
    }

    @EventHandler
    public void on(CategoryCreatedEvent event) {
        if (!categories.existsById(event.id())) {
            categories.save(new Category(
                event.id(),
                event.nom(),
                event.description()
            ));
            System.out.println("Category projection saved: " + event.id());
        }
    }

    @EventHandler
    public void on(ProductCreatedEvent event) {
        if (!products.existsById(event.id())) {
            products.save(new Product(
                event.id(),
                event.nom(),
                event.categoryId(),
                event.prix(),
                event.quantiteStock(),
                event.etat()
            ));
            System.out.println("Product projection saved: " + event.id());
        }
    }
}