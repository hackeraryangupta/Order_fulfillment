
package com.fulfillment.orderservice.controller;

import java.net.URI;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import com.fulfillment.orderservice.dto.OrderPageResponse;
import com.fulfillment.orderservice.dto.OrderRequest;
import com.fulfillment.orderservice.dto.OrderResponse;
import com.fulfillment.orderservice.service.OrderService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    // Create order
    @PostMapping
    public ResponseEntity<OrderResponse> createOrder(
            @Valid @RequestBody OrderRequest request,
            @AuthenticationPrincipal Jwt jwt) {

        String customerId = jwt.getSubject();

        OrderResponse response =
                orderService.createOrder(request, customerId);

        URI location = ServletUriComponentsBuilder
                .fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(response.getId())
                .toUri();

        return ResponseEntity.created(location).body(response);
    }

    // Get order by ID - only the owner can access it
    @GetMapping("/{id}")
    public ResponseEntity<OrderResponse> getOrder(
            @PathVariable UUID id,
            @AuthenticationPrincipal Jwt jwt) {

        String customerId = jwt.getSubject();

        OrderResponse response =
                orderService.getOrder(id, customerId);

        return ResponseEntity.ok(response);
    }

    // Get only the logged-in customer's orders
    @GetMapping
    public ResponseEntity<OrderPageResponse> getAllOrders(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @AuthenticationPrincipal Jwt jwt) {

        if (page < 0 || size < 1 || size > 100) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Invalid page or size");
        }

        String customerId = jwt.getSubject();

        Pageable pageable = PageRequest.of(
                page,
                size,
                Sort.by(
                        Sort.Order.desc("createdAt"),
                        Sort.Order.asc("id")
                )
        );

        Page<OrderResponse> result =
                orderService.getAllOrders(pageable, customerId);

        OrderPageResponse response = new OrderPageResponse(
                result.getNumber(),
                result.getSize(),
                result.getContent()
        );

        return ResponseEntity.ok(response);
    }
}
