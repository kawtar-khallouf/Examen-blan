package org.sid.inventorycommandservice.controllers;

import jakarta.validation.Valid;
import org.axonframework.commandhandling.gateway.CommandGateway;
import org.sid.inventorycommandservice.commands.CreateCategoryCommand;
import org.sid.inventorycommandservice.dto.CreateCategoryRequest;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/categories")
public class CategoryCommandController {

    private final CommandGateway commandGateway;

    public CategoryCommandController(CommandGateway commandGateway) {
        this.commandGateway = commandGateway;
    }

    @PostMapping
    public ResponseEntity<Map<String, String>> createCategory(
            @Valid @RequestBody CreateCategoryRequest request) {

        String id = UUID.randomUUID().toString();

        commandGateway.sendAndWait(
                new CreateCategoryCommand(
                        id,
                        request.nom(),
                        request.description()
                )
        );

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(Map.of(
                        "id", id,
                        "message", "Categorie creee avec succes"
                ));
    }
}