package org.sid.inventorycommandservice.controllers;

import jakarta.validation.Valid;
import org.axonframework.commandhandling.gateway.CommandGateway;
import org.sid.inventorycommandservice.commands.CreateProductCommand;
import org.sid.inventorycommandservice.dto.CreateProductRequest;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/products")
public class ProductCommandController {

    private final CommandGateway commandGateway;

    public ProductCommandController(CommandGateway commandGateway) {
        this.commandGateway = commandGateway;
    }

    @PostMapping
    public ResponseEntity<Map<String, String>> createProduct(
            @Valid @RequestBody CreateProductRequest request) {

        String id = UUID.randomUUID().toString();

        commandGateway.sendAndWait(
                new CreateProductCommand(
                        id,
                        request.nom(),
                        request.categoryId(),
                        request.prix(),
                        request.quantiteStock(),
                        request.etat()
                )
        );

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(Map.of(
                        "id", id,
                        "message", "Produit cree avec succes"
                ));
    }
}