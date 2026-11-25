package com.easyroute.chapathidelivery.orders.domain;

public enum OrderStatus {
    PLACED,
    CONFIRMED,
    PREPARING,
    READY_FOR_DELIVERY,
    ASSIGNED,
    OUT_FOR_DELIVERY,
    DELIVERED,
    PARTIALLY_DELIVERED,
    DELIVERY_FAILED,
    REMAINING_CANCELLED,
    CANCELLED
}
