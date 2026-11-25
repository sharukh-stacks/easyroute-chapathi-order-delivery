package com.easyroute.chapathidelivery.delivery.domain;

import com.easyroute.chapathidelivery.orders.domain.CustomerOrder;
import com.easyroute.chapathidelivery.user.domain.DeliveryStaff;
import com.easyroute.chapathidelivery.user.domain.User;
import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "deliveries")
public class Delivery {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @OneToOne(fetch = FetchType.LAZY, optional = false) @JoinColumn(name = "order_id", unique = true)
    private CustomerOrder order;
    @ManyToOne(fetch = FetchType.LAZY, optional = false) @JoinColumn(name = "assigned_staff_id")
    private DeliveryStaff assignedStaff;
    @ManyToOne(fetch = FetchType.LAZY, optional = false) @JoinColumn(name = "assigned_by")
    private User assignedBy;
    @Column(name = "assigned_at", nullable = false)
    private Instant assignedAt = Instant.now();
    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt = Instant.now();

    protected Delivery() { }
    public Delivery(CustomerOrder order, DeliveryStaff staff, User assignedBy) {
        this.order = order; this.assignedStaff = staff; this.assignedBy = assignedBy;
    }
    public void reassign(DeliveryStaff staff, User actor) { assignedStaff = staff; assignedBy = actor; assignedAt = Instant.now(); updatedAt = Instant.now(); }
    public Long getId() { return id; }
    public CustomerOrder getOrder() { return order; }
    public DeliveryStaff getAssignedStaff() { return assignedStaff; }
}
