package com.fulfillment.inventory_service.repository;

import com.fulfillment.inventory_service.entity.Reservation;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ReservationRepository extends JpaRepository<Reservation,Long> {
    Optional<Reservation> findByOrderId(String orderId);
}
