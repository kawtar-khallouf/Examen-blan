package org.sid.orderqueryservice.entities;

import jakarta.persistence.*;
import java.math.BigDecimal;

@Embeddable
public class OrderLineEntity {

    private String id;
    private String productId;
    private int quantite;

    @Column(precision = 12, scale = 2)
    private BigDecimal prixUnitaire;

    @Column(precision = 12, scale = 2)
    private BigDecimal remise;

    public OrderLineEntity() {}

    public OrderLineEntity(String id, String productId,
                           int quantite, BigDecimal prixUnitaire,
                           BigDecimal remise) {
        this.id = id;
        this.productId = productId;
        this.quantite = quantite;
        this.prixUnitaire = prixUnitaire;
        this.remise = remise;
    }

    public String getId() { return id; }
    public String getProductId() { return productId; }
    public int getQuantite() { return quantite; }
    public BigDecimal getPrixUnitaire() { return prixUnitaire; }
    public BigDecimal getRemise() { return remise; }
}