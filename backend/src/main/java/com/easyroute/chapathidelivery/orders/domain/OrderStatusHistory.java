package com.easyroute.chapathidelivery.orders.domain;

import com.easyroute.chapathidelivery.user.domain.User;
import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "order_status_history")
public class OrderStatusHistory {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(fetch = FetchType.LAZY, optional = false) @JoinColumn(name = "order_id")
    private CustomerOrder order;
    @Enumerated(EnumType.STRING) @Column(name = "previous_status", length = 32)
    private OrderStatus previousStatus;
    @Enumerated(EnumType.STRING) @Column(name = "new_status", nullable = false, length = 32)
    private OrderStatus newStatus;
    @ManyToOne(fetch = FetchType.LAZY, optional = false) @JoinColumn(name = "changed_by")
    private User changedBy;
    @Column(name = "changed_at", nullable = false)
    private Instant changedAt = Instant.now();
    @Column(length = 500)
    private String note;

    protected OrderStatusHistory() { }
    public OrderStatusHistory(CustomerOrder order, OrderStatus previous, OrderStatus next, User actor, String note) {
        this.order = order; this.previousStatus = previous; this.newStatus = next; this.changedBy = actor; this.note = note;
    }
}
