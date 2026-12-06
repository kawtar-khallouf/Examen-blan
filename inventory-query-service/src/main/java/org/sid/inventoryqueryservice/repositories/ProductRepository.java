package org.sid.inventoryqueryservice.repositories;

import java.util.List;
import org.sid.inventoryqueryservice.entities.Product;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProductRepository
        extends JpaRepository<Product, String> {

    List<Product> findByCategoryId(String categoryId);
}