
package com.fulfillment.orderservice.repository;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import com.fulfillment.orderservice.entity.CustomerOrder;

public interface OrderRepository
        extends JpaRepository<CustomerOrder, UUID> {

    // Fetch only orders belonging to a particular customer
    Page<CustomerOrder> findAllByCustomerId(
            String customerId,
            Pageable pageable
    );

    // Fetch a particular order only if it belongs to that customer
    Optional<CustomerOrder> findByIdAndCustomerId(
            UUID id,
            String customerId
    );
}
