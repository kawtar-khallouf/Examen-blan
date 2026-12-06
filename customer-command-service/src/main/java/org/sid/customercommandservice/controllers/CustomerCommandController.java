
package org.sid.customercommandservice.controllers;

import jakarta.validation.Valid;
import org.axonframework.commandhandling.gateway.CommandGateway;

import org.sid.customercommandservice.commands.CreateCustomerCommand;
import org.sid.customercommandservice.dto.CreateCustomerRequest;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/customers")
public class CustomerCommandController {

    private final CommandGateway commandGateway;

    public CustomerCommandController(
            CommandGateway commandGateway
    ) {
        this.commandGateway = commandGateway;
    }

    @PostMapping
    public ResponseEntity<Map<String, String>> createCustomer(
            @Valid @RequestBody CreateCustomerRequest request
    ) {

        String customerId = UUID.randomUUID().toString();

        CreateCustomerCommand command =
                new CreateCustomerCommand(
                        customerId,
                        request.nom(),
                        request.adresse(),
                        request.email(),
                        request.telephone()
                );

        commandGateway.sendAndWait(command);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(Map.of(
                        "id", customerId,
                        "message", "Client cree avec succes"
                ));
    }
}
