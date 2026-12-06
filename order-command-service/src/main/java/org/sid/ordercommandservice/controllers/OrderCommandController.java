package org.sid.ordercommandservice.controllers;

import org.axonframework.commandhandling.gateway.CommandGateway;
import org.sid.ordercommandservice.commands.CreateOrderCommand;
import org.sid.ordercommandservice.dto.CreateOrderRequest;
import org.sid.ordercommandservice.models.OrderLine;

import jakarta.validation.Valid;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("/orders")
public class OrderCommandController {

    private final CommandGateway gateway;

    public OrderCommandController(CommandGateway gateway) {
        this.gateway = gateway;
    }

    @PostMapping
    public ResponseEntity<Map<String, String>> create(
            @Valid @RequestBody CreateOrderRequest request) {

        String id = UUID.randomUUID().toString();

        List<OrderLine> lignes = new ArrayList<>();

        request.lignes().forEach(l -> lignes.add(
            new OrderLine(
                UUID.randomUUID().toString(),
                l.productId(),
                l.quantite(),
                l.prixUnitaire(),
                l.remise()
            )
        ));

        gateway.sendAndWait(new CreateOrderCommand(
            id,
            request.customerId(),
            request.dateLivraison(),
            request.adresseLivraison(),
            lignes
        ));

        return ResponseEntity.status(HttpStatus.CREATED)
            .body(Map.of(
                "id", id,
                "message", "Commande creee avec succes"
            ));
    }
}