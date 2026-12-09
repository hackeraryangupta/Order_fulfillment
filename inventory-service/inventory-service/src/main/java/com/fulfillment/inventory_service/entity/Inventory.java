
package com.fulfillment.inventory_service.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.Positive;

@Entity
@Table(name = "inventory")
public class Inventory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "sku", nullable = false, unique = true)
    private String sku;

    @Positive
    @Column(name = "available_quantity", nullable = false)
    private Integer availableQuantity;

    // Default constructor
    public Inventory() {
    }

    // Parameterized constructor
    public Inventory(Long id, String sku, Integer availableQuantity) {
        this.id = id;
        this.sku = sku;
        this.availableQuantity = availableQuantity;
    }

    // Getters and setters

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getSku() {
        return sku;
    }

    public void setSku(String sku) {
        this.sku = sku;
    }

    public Integer getAvailableQuantity() {
        return availableQuantity;
    }

    public void setAvailableQuantity(Integer availableQuantity) {
        this.availableQuantity = availableQuantity;
    }
}
