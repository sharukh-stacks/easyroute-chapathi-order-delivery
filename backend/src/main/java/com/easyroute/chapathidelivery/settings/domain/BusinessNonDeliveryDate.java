package com.easyroute.chapathidelivery.settings.domain;

import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
@Table(name = "business_non_delivery_dates")
public class BusinessNonDeliveryDate {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "closed_date", nullable = false, unique = true)
    private LocalDate closedDate;
    @Column(length = 200)
    private String reason;
    protected BusinessNonDeliveryDate() { }
    public BusinessNonDeliveryDate(LocalDate date, String reason) { closedDate = date; this.reason = reason; }
    public Long getId() { return id; }
    public LocalDate getClosedDate() { return closedDate; }
    public String getReason() { return reason; }
}
