package com.easyroute.chapathidelivery.delivery.domain;

import com.easyroute.chapathidelivery.orders.domain.OrderItem;
import jakarta.persistence.*;

@Entity
@Table(name = "delivery_attempt_items")
public class DeliveryAttemptItem {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(fetch = FetchType.LAZY, optional = false) @JoinColumn(name = "attempt_id")
    private DeliveryAttempt attempt;
    @ManyToOne(fetch = FetchType.LAZY, optional = false) @JoinColumn(name = "order_item_id")
    private OrderItem orderItem;
    @Column(name = "quantity_delivered", nullable = false)
    private int quantityDelivered;

    protected DeliveryAttemptItem() { }
    public DeliveryAttemptItem(OrderItem orderItem, int quantity) { this.orderItem = orderItem; this.quantityDelivered = quantity; }
    void setAttempt(DeliveryAttempt attempt) { this.attempt = attempt; }
}
