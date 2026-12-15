package com.autoxpress.app.dto;

import com.autoxpress.app.model.Inventory;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Form DTO for creating and editing stock items (BoostMyTool Spring MVC pattern).
 * Validated automatically by @Valid + BindingResult in AutoXpressController.
 */
public class InventoryDto {

    @NotBlank(message = "Item name is required")
    @Size(max = 150, message = "Item name cannot exceed 150 characters")
    private String itemName;

    @NotBlank(message = "Category is required")
    private String category = "NEW_TIRE";

    @NotBlank(message = "Vehicle size / compatibility is required")
    @Size(max = 120, message = "Vehicle size cannot exceed 120 characters")
    private String vehicleSize;

    @NotBlank(message = "Origin country is required")
    private String originCountry = "Italy";

    @NotNull(message = "Quantity is required")
    @Min(value = 0, message = "Quantity cannot be negative")
    private Integer quantity = 10;

    @NotNull(message = "Unit cost is required")
    @DecimalMin(value = "1", message = "Unit cost must be at least 1 UGX")
    private BigDecimal unitCost;

    @NotNull(message = "Resale price is required")
    @DecimalMin(value = "1", message = "Resale price must be at least 1 UGX")
    private BigDecimal resalePrice;

    @NotNull(message = "Arrival date is required")
    private LocalDate arrivalDate = LocalDate.now();

    public InventoryDto() {
    }

    public static InventoryDto fromEntity(Inventory item) {
        InventoryDto dto = new InventoryDto();
        dto.setItemName(item.getItemName());
        dto.setCategory(item.getCategory());
        dto.setVehicleSize(item.getVehicleSize());
        dto.setOriginCountry(item.getOriginCountry());
        dto.setQuantity(item.getQuantity());
        dto.setUnitCost(item.getUnitCost());
        dto.setResalePrice(item.getResalePrice());
        dto.setArrivalDate(item.getArrivalDate());
        return dto;
    }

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
