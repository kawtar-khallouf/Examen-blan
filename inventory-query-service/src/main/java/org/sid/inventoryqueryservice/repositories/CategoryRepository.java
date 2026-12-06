package org.sid.inventoryqueryservice.repositories;

import org.sid.inventoryqueryservice.entities.Category;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CategoryRepository
        extends JpaRepository<Category, String> {
}