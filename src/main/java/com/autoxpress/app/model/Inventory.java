package com.autoxpress.app.model;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Table 1: stock
 * Stores imported brand-new tires, used tires, and car spare parts
 * with their origin country, current stock quantity, unit cost, and resale price.
 */
@Entity
@Table(name = "stock")
public class Inventory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "item_name", nullable = false, length = 150)
    private String itemName;

    @Column(name = "category", nullable = false, length = 30)
    private String category; // NEW_TIRE, USED_TIRE, SPARE_PART

    @Column(name = "vehicle_size", nullable = false, length = 120)
    private String vehicleSize;

    @Column(name = "origin_country", nullable = false, length = 30)
    private String originCountry; // Italy, Germany, Japan, Kenya, China

    @Column(name = "quantity", nullable = false)
    private Integer quantity;

    @Column(name = "unit_cost", nullable = false, precision = 12, scale = 2)
    private BigDecimal unitCost;

    @Column(name = "resale_price", nullable = false, precision = 12, scale = 2)
    private BigDecimal resalePrice;

    @Column(name = "arrival_date", nullable = false)
    private LocalDate arrivalDate;

    public Inventory() {
    }

    public Inventory(String itemName, String category, String vehicleSize, String originCountry,
                     Integer quantity, BigDecimal unitCost, BigDecimal resalePrice, LocalDate arrivalDate) {
        this.itemName = itemName;
        this.category = category;
        this.vehicleSize = vehicleSize;
        this.originCountry = originCountry;
        this.quantity = quantity;
        this.unitCost = unitCost;
        this.resalePrice = resalePrice;
        this.arrivalDate = arrivalDate;
    }

    // Simple helper methods used directly in Thymeleaf templates and controller
    public BigDecimal getUnitMargin() {
        return resalePrice.subtract(unitCost);
    }

    public BigDecimal getTotalCostValue() {
        return unitCost.multiply(BigDecimal.valueOf(quantity));
    }

    public boolean isLowStock() {
        return quantity != null && quantity <= 5;
    }

    // Getters & Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getItemName() { return itemName; }
    public void setItemName(String itemName) { this.itemName = itemName; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public String getVehicleSize() { return vehicleSize; }
    public void setVehicleSize(String vehicleSize) { this.vehicleSize = vehicleSize; }

    public String getOriginCountry() { return originCountry; }
    public void setOriginCountry(String originCountry) { this.originCountry = originCountry; }

    public Integer getQuantity() { return quantity; }
    public void setQuantity(Integer quantity) { this.quantity = quantity; }

    public BigDecimal getUnitCost() { return unitCost; }
    public void setUnitCost(BigDecimal unitCost) { this.unitCost = unitCost; }

    public BigDecimal getResalePrice() { return resalePrice; }
    public void setResalePrice(BigDecimal resalePrice) { this.resalePrice = resalePrice; }

    public LocalDate getArrivalDate() { return arrivalDate; }
    public void setArrivalDate(LocalDate arrivalDate) { this.arrivalDate = arrivalDate; }
}
