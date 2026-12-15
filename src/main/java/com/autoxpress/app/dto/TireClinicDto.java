package com.autoxpress.app.dto;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Form DTO for logging a Tire Clinic repair service via @Valid @ModelAttribute + BindingResult.
 */
public class TireClinicDto {

    @NotBlank(message = "Motorist name is required")
    @Size(max = 150, message = "Motorist name cannot exceed 150 characters")
    private String motoristName;

    @NotBlank(message = "Phone number is required")
    @Size(max = 30, message = "Phone number cannot exceed 30 characters")
    private String motoristPhone;

    @NotBlank(message = "Vehicle registration is required")
    @Size(max = 30, message = "Vehicle registration cannot exceed 30 characters")
    private String vehicleReg;

    @NotBlank(message = "Damage description is required")
    @Size(max = 300, message = "Damage description cannot exceed 300 characters")
    private String damageDescription;

    @NotBlank(message = "Service done is required")
    @Size(max = 300, message = "Service done cannot exceed 300 characters")
    private String serviceDone;

    @NotNull(message = "Service fee is required")
    @DecimalMin(value = "1", message = "Service fee must be at least 1 UGX")
    private BigDecimal serviceFee;

    @NotBlank(message = "Payment status is required")
    private String paymentStatus = "PAID";

    @NotNull(message = "Service date is required")
    private LocalDate serviceDate = LocalDate.now();

    public String getMotoristName() { return motoristName; }
    public void setMotoristName(String motoristName) { this.motoristName = motoristName; }

    public String getMotoristPhone() { return motoristPhone; }
    public void setMotoristPhone(String motoristPhone) { this.motoristPhone = motoristPhone; }

    public String getVehicleReg() { return vehicleReg; }
    public void setVehicleReg(String vehicleReg) { this.vehicleReg = vehicleReg; }

    public String getDamageDescription() { return damageDescription; }
    public void setDamageDescription(String damageDescription) { this.damageDescription = damageDescription; }

    public String getServiceDone() { return serviceDone; }
    public void setServiceDone(String serviceDone) { this.serviceDone = serviceDone; }

    public BigDecimal getServiceFee() { return serviceFee; }
    public void setServiceFee(BigDecimal serviceFee) { this.serviceFee = serviceFee; }

    public String getPaymentStatus() { return paymentStatus; }
    public void setPaymentStatus(String paymentStatus) { this.paymentStatus = paymentStatus; }

    public LocalDate getServiceDate() { return serviceDate; }
    public void setServiceDate(LocalDate serviceDate) { this.serviceDate = serviceDate; }
}
