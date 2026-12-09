
package com.fulfillment.orderservice.service;

import java.time.Instant;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.fulfillment.orderservice.client.InventoryClient;
import com.fulfillment.orderservice.dto.OrderRequest;
import com.fulfillment.orderservice.dto.OrderResponse;
import com.fulfillment.orderservice.dto.ReservationRequest;
import com.fulfillment.orderservice.dto.ReservationResponse;
import com.fulfillment.orderservice.entity.CustomerOrder;
import com.fulfillment.orderservice.enums.OrderStatus;
import com.fulfillment.orderservice.enums.ReservationStatus;
import com.fulfillment.orderservice.repository.OrderRepository;

@Service
public class OrderService {

    private final OrderRepository orderRepository;
    private final InventoryClient inventoryClient;

    public OrderService(
            OrderRepository orderRepository,
            InventoryClient inventoryClient) {

        this.orderRepository = orderRepository;
        this.inventoryClient = inventoryClient;
    }


    public OrderResponse createOrder(OrderRequest request, String customerId) {

        // 1. Generate Order UUID
        UUID orderId = UUID.randomUUID();

        // 2. Create reservation request
        ReservationRequest reservationRequest =
                new ReservationRequest(
                        request.getSku(),
                        request.getQuantity()
                );

        // 3. Call Inventory Service through Feign
        ReservationResponse reservationResponse =
                inventoryClient.reserve(
                        orderId.toString(),
                        reservationRequest
                );

        // 4. Validate Inventory response
        if (reservationResponse == null ||
                reservationResponse.getStatus() == null) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_GATEWAY,
                    "Invalid response from Inventory Service"
            );
        }

        // 5. Map Inventory status to Order status
        OrderStatus orderStatus;

        if (reservationResponse.getStatus() == ReservationStatus.RESERVED) {
            orderStatus = OrderStatus.RESERVED;
        } else {
            orderStatus = OrderStatus.REJECTED;
        }

        // 6. Create Order entity
        CustomerOrder order = new CustomerOrder();

        order.setId(orderId);
        order.setSku(request.getSku());
        order.setQuantity(request.getQuantity());
        order.setStatus(orderStatus);

        // Actual Keycloak customer ID
        order.setCustomerId(customerId);

        order.setCreatedAt(Instant.now());

        // 7. Save Order
        CustomerOrder savedOrder = orderRepository.save(order);

        return convertToResponse(savedOrder);
    }



    public OrderResponse getOrder(UUID id, String customerId) {

        CustomerOrder order = orderRepository
                .findByIdAndCustomerId(id, customerId)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Order not found"
                        ));

        return convertToResponse(order);
    }

    public Page<OrderResponse> getAllOrders(
            Pageable pageable, String customerId) {

        return orderRepository
                .findAllByCustomerId(customerId, pageable)
                .map(this::convertToResponse);
    }

    public Page<OrderResponse> getAllOrders(Pageable pageable) {

        return orderRepository.findAll(pageable)
                .map(this::convertToResponse);
    }

    private OrderResponse convertToResponse(CustomerOrder order) {

        return new OrderResponse(
                order.getId(),
                order.getSku(),
                order.getQuantity(),
                order.getStatus(),
                order.getCreatedAt()
        );
    }
}
