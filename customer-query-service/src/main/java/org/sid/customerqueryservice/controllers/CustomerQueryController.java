package org.sid.customerqueryservice.controllers;

import org.sid.customerqueryservice.entities.Customer;
import org.sid.customerqueryservice.repositories.CustomerRepository;

import org.springframework.web.bind.annotation.*;
import org.springframework.http.ResponseEntity;

import java.util.List;

@RestController
@RequestMapping("/customers")
public class CustomerQueryController {

    private final CustomerRepository repository;

    public CustomerQueryController(CustomerRepository repository) {
        this.repository = repository;
    }

    @GetMapping
    public List<Customer> getAllCustomers() {
        return repository.findAll();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Customer> getCustomerById(
            @PathVariable String id
    ) {
        return repository.findById(id)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }
}