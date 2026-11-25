package com.easyroute.chapathidelivery.settings.domain;

import jakarta.persistence.*;

@Entity
@Table(name = "business_non_delivery_weekdays")
public class BusinessNonDeliveryWeekday {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "iso_day_of_week", nullable = false, unique = true)
    private int isoDayOfWeek;
    @Column(length = 200)
    private String reason;
    protected BusinessNonDeliveryWeekday() { }
    public BusinessNonDeliveryWeekday(int isoDayOfWeek, String reason) { this.isoDayOfWeek = isoDayOfWeek; this.reason = reason; }
    public int getIsoDayOfWeek() { return isoDayOfWeek; }
    public String getReason() { return reason; }
}
