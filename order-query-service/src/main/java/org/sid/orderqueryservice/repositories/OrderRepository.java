package org.sid.orderqueryservice.repositories;

import org.sid.orderqueryservice.entities.OrderEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OrderRepository extends JpaRepository<OrderEntity, String> {
}