package org.sid.ordercommandservice.events;

import java.util.List;
import org.sid.ordercommandservice.models.OrderLine;
import org.sid.ordercommandservice.enums.OrderStatus;

public class OrderCreatedEvent {

    private String id;
    private String customerId;
    private String dateCommande;
    private String dateLivraison;
    private String adresseLivraison;
    private OrderStatus statut;
    private List<OrderLine> lignes;

    public OrderCreatedEvent() {}

    public OrderCreatedEvent(String id, String customerId,
            String dateCommande, String dateLivraison,
            String adresseLivraison, OrderStatus statut,
            List<OrderLine> lignes) {
        this.id = id;
        this.customerId = customerId;
        this.dateCommande = dateCommande;
        this.dateLivraison = dateLivraison;
        this.adresseLivraison = adresseLivraison;
        this.statut = statut;
        this.lignes = lignes;
    }

    public String id() { return id; }
    public String customerId() { return customerId; }
    public String dateCommande() { return dateCommande; }
    public String dateLivraison() { return dateLivraison; }
    public String adresseLivraison() { return adresseLivraison; }
    public OrderStatus statut() { return statut; }
    public List<OrderLine> lignes() { return lignes; }
}