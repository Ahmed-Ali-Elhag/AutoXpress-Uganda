package com.autoxpress.app.model;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Table 3: clinic
 * Simple log for repairing and servicing motorists' damaged tires at Kisenyi.
 */
@Entity
@Table(name = "clinic")
public class TireClinic {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "motorist_name", nullable = false, length = 150)
    private String motoristName;

    @Column(name = "motorist_phone", nullable = false, length = 30)
    private String motoristPhone;

    @Column(name = "vehicle_reg", nullable = false, length = 30)
    private String vehicleReg;

    @Column(name = "damage_description", nullable = false, length = 300)
    private String damageDescription;

    @Column(name = "service_done", nullable = false, length = 300)
    private String serviceDone;

    @Column(name = "service_fee", nullable = false, precision = 12, scale = 2)
    private BigDecimal serviceFee;

    @Column(name = "payment_status", nullable = false, length = 20)
    private String paymentStatus; // PAID, DEFERRED

    @Column(name = "service_date", nullable = false)
    private LocalDate serviceDate;

    public TireClinic() {
    }

    public TireClinic(String motoristName, String motoristPhone, String vehicleReg, String damageDescription,
                      String serviceDone, BigDecimal serviceFee, String paymentStatus, LocalDate serviceDate) {
        this.motoristName = motoristName;
        this.motoristPhone = motoristPhone;
        this.vehicleReg = vehicleReg;
        this.damageDescription = damageDescription;
        this.serviceDone = serviceDone;
        this.serviceFee = serviceFee;
        this.paymentStatus = paymentStatus;
        this.serviceDate = serviceDate;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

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
