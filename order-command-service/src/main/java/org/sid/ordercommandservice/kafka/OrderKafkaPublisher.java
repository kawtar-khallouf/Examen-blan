package org.sid.ordercommandservice.kafka;

import org.axonframework.eventhandling.EventHandler;
import org.axonframework.config.ProcessingGroup;
import org.sid.ordercommandservice.events.OrderCreatedEvent;
import org.sid.ordercommandservice.models.OrderLine;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;
import java.math.BigDecimal;

@Component
@ProcessingGroup("order-kafka-publisher")
public class OrderKafkaPublisher {

    private final KafkaTemplate<String, String> kafka;

    public OrderKafkaPublisher(KafkaTemplate<String, String> kafka) {
        this.kafka = kafka;
    }

    @EventHandler
    public void on(OrderCreatedEvent event) {

        BigDecimal total = BigDecimal.ZERO;

        for (OrderLine ligne : event.lignes()) {
            total = total.add(
                ligne.prixUnitaire()
                    .multiply(BigDecimal.valueOf(ligne.quantite()))
                    .subtract(ligne.remise())
            );
        }

        String json = "{\"orderId\":\"" + event.id()
            + "\",\"total\":" + total.toPlainString()
            + ",\"count\":1"
            + ",\"dateCommande\":\"" + event.dateCommande()
            + "\"}";

        kafka.send("orders.events", event.id(), json)
            .whenComplete((result, error) -> {
                if (error != null) {
                    System.err.println("Erreur Kafka: " + error.getMessage());
                } else {
                    System.out.println("Order event sent to Kafka: " + event.id());
                }
            });
    }
}