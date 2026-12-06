package org.sid.ordercommandservice.commands;

import java.util.List;
import org.sid.ordercommandservice.models.OrderLine;

public class CreateOrderCommand {

    private String id;
    private String customerId;
    private String dateLivraison;
    private String adresseLivraison;
    private List<OrderLine> lignes;

    public CreateOrderCommand() {}

    public CreateOrderCommand(String id, String customerId,
            String dateLivraison, String adresseLivraison,
            List<OrderLine> lignes) {
        this.id = id;
        this.customerId = customerId;
        this.dateLivraison = dateLivraison;
        this.adresseLivraison = adresseLivraison;
        this.lignes = lignes;
    }

    public String id() { return id; }
    public String customerId() { return customerId; }
    public String dateLivraison() { return dateLivraison; }
    public String adresseLivraison() { return adresseLivraison; }
    public List<OrderLine> lignes() { return lignes; }
}