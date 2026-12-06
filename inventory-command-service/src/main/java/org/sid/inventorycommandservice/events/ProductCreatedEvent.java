package org.sid.inventorycommandservice.events;

import java.math.BigDecimal;
import org.sid.inventorycommandservice.enums.ProductState;

public class ProductCreatedEvent {

    private String id;
    private String nom;
    private String categoryId;
    private BigDecimal prix;
    private int quantiteStock;
    private ProductState etat;

    public ProductCreatedEvent() {}

    public ProductCreatedEvent(
            String id,
            String nom,
            String categoryId,
            BigDecimal prix,
            int quantiteStock,
            ProductState etat
    ) {
        this.id = id;
        this.nom = nom;
        this.categoryId = categoryId;
        this.prix = prix;
        this.quantiteStock = quantiteStock;
        this.etat = etat;
    }

    public String id() { return id; }
    public String nom() { return nom; }
    public String categoryId() { return categoryId; }
    public BigDecimal prix() { return prix; }
    public int quantiteStock() { return quantiteStock; }
    public ProductState etat() { return etat; }
}