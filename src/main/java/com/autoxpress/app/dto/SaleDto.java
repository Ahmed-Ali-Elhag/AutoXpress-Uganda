package com.autoxpress.app.dto;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Form DTO for recording a Cash or Deferred sale via @Valid @ModelAttribute + BindingResult.
 */
public class SaleDto {

    @NotNull(message = "Please select a stock item")
    private Long inventoryId;

    @NotBlank(message = "Customer name is required")
    @Size(max = 150, message = "Customer name cannot exceed 150 characters")
    private String customerName;

    @NotBlank(message = "Customer type is required")
    private String customerType = "INDIVIDUAL";

    @NotNull(message = "Quantity sold is required")
    @Min(value = 1, message = "Quantity sold must be at least 1")
    private Integer quantitySold = 1;

    @NotBlank(message = "Payment type is required")
    private String paymentType = "CASH";

    @DecimalMin(value = "0", message = "Initial deposit cannot be negative")
    private BigDecimal amountPaid = BigDecimal.ZERO;

    private LocalDate dueDate = LocalDate.now().plusDays(30);

    @NotNull(message = "Sale date is required")
    private LocalDate saleDate = LocalDate.now();

    public Long getInventoryId() { return inventoryId; }
    public void setInventoryId(Long inventoryId) { this.inventoryId = inventoryId; }

    public String getCustomerName() { return customerName; }
    public void setCustomerName(String customerName) { this.customerName = customerName; }

    public String getCustomerType() { return customerType; }
    public void setCustomerType(String customerType) { this.customerType = customerType; }

    public Integer getQuantitySold() { return quantitySold; }
    public void setQuantitySold(Integer quantitySold) { this.quantitySold = quantitySold; }

    public String getPaymentType() { return paymentType; }
    public void setPaymentType(String paymentType) { this.paymentType = paymentType; }

    public BigDecimal getAmountPaid() { return amountPaid; }
    public void setAmountPaid(BigDecimal amountPaid) { this.amountPaid = amountPaid; }

    public LocalDate getDueDate() { return dueDate; }
    public void setDueDate(LocalDate dueDate) { this.dueDate = dueDate; }

    public LocalDate getSaleDate() { return saleDate; }
    public void setSaleDate(LocalDate saleDate) { this.saleDate = saleDate; }
}
