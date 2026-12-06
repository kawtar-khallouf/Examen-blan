package org.sid.ordercommandservice.models;

import java.math.BigDecimal;

public class OrderLine {

    private String id;
    private String productId;
    private int quantite;
    private BigDecimal prixUnitaire;
    private BigDecimal remise;

    public OrderLine() {}

    public OrderLine(String id, String productId, int quantite,
                     BigDecimal prixUnitaire, BigDecimal remise) {
        this.id = id;
        this.productId = productId;
        this.quantite = quantite;
        this.prixUnitaire = prixUnitaire;
        this.remise = remise;
    }

    public String id() { return id; }
    public String productId() { return productId; }
    public int quantite() { return quantite; }
    public BigDecimal prixUnitaire() { return prixUnitaire; }
    public BigDecimal remise() { return remise; }
}