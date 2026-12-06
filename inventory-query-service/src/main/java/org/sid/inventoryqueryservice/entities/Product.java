package org.sid.inventoryqueryservice.entities;

import jakarta.persistence.*;
import java.math.BigDecimal;
import org.sid.inventorycommandservice.enums.ProductState;

@Entity
@Table(name = "products")
public class Product {

    @Id
    private String id;

    @Column(nullable = false)
    private String nom;

    @Column(nullable = false)
    private String categoryId;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal prix;

    private int quantiteStock;

    @Enumerated(EnumType.STRING)
    private ProductState etat;

    public Product() {}

    public Product(String id, String nom, String categoryId,
                   BigDecimal prix, int quantiteStock,
                   ProductState etat) {
        this.id = id;
        this.nom = nom;
        this.categoryId = categoryId;
        this.prix = prix;
        this.quantiteStock = quantiteStock;
        this.etat = etat;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; }

    public String getCategoryId() { return categoryId; }
    public void setCategoryId(String categoryId) {
        this.categoryId = categoryId;
    }

    public BigDecimal getPrix() { return prix; }
    public void setPrix(BigDecimal prix) { this.prix = prix; }

    public int getQuantiteStock() { return quantiteStock; }
    public void setQuantiteStock(int quantiteStock) {
        this.quantiteStock = quantiteStock;
    }

    public ProductState getEtat() { return etat; }
    public void setEtat(ProductState etat) {
        this.etat = etat;
    }
}