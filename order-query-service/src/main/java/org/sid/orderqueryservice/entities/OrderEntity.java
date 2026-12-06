package org.sid.orderqueryservice.entities;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import org.sid.ordercommandservice.enums.OrderStatus;

@Entity
@Table(name = "orders")
public class OrderEntity {

    @Id
    private String id;

    private String customerId;
    private LocalDateTime dateCommande;
    private LocalDateTime dateLivraison;
    private String adresseLivraison;

    @Enumerated(EnumType.STRING)
    private OrderStatus statut;

    @Column(precision = 14, scale = 2)
    private BigDecimal total;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(
        name = "order_lines",
        joinColumns = @JoinColumn(name = "order_id")
    )
    private List<OrderLineEntity> lignes = new ArrayList<>();

    public OrderEntity() {}

    public String getId() { return id; }
    public void setId(String v) { id = v; }

    public String getCustomerId() { return customerId; }
    public void setCustomerId(String v) { customerId = v; }

    public LocalDateTime getDateCommande() { return dateCommande; }
    public void setDateCommande(LocalDateTime v) { dateCommande = v; }

    public LocalDateTime getDateLivraison() { return dateLivraison; }
    public void setDateLivraison(LocalDateTime v) { dateLivraison = v; }

    public String getAdresseLivraison() { return adresseLivraison; }
    public void setAdresseLivraison(String v) { adresseLivraison = v; }

    public OrderStatus getStatut() { return statut; }
    public void setStatut(OrderStatus v) { statut = v; }

    public BigDecimal getTotal() { return total; }
    public void setTotal(BigDecimal v) { total = v; }

    public List<OrderLineEntity> getLignes() { return lignes; }
    public void setLignes(List<OrderLineEntity> v) { lignes = v; }
}