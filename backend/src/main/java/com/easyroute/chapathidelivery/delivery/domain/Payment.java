package com.easyroute.chapathidelivery.delivery.domain;

import com.easyroute.chapathidelivery.orders.domain.CustomerOrder;
import com.easyroute.chapathidelivery.user.domain.User;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "payments")
public class Payment {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(fetch = FetchType.LAZY, optional = false) @JoinColumn(name = "order_id")
    private CustomerOrder order;
    @ManyToOne(fetch = FetchType.LAZY, optional = false) @JoinColumn(name = "collected_by")
    private User collectedBy;
    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal amount;
    @Enumerated(EnumType.STRING) @Column(nullable = false, length = 16)
    private PaymentMethod method;
    @Enumerated(EnumType.STRING) @Column(nullable = false, length = 16)
    private PaymentStatus status;
    @Column(name = "reference_number", length = 120)
    private String referenceNumber;
    @Column(name = "collected_at", nullable = false)
    private Instant collectedAt = Instant.now();
    @Column(length = 300)
    private String notes;

    protected Payment() { }
    public Payment(CustomerOrder order, User actor, BigDecimal amount, PaymentMethod method, String reference, String notes) {
        this.order = order; this.collectedBy = actor; this.amount = amount; this.method = method;
        this.referenceNumber = reference; this.notes = notes; this.status = PaymentStatus.COLLECTED;
    }
    public Long getId() { return id; }
    public BigDecimal getAmount() { return amount; }
    public PaymentMethod getMethod() { return method; }
    public PaymentStatus getStatus() { return status; }
    public String getReferenceNumber() { return referenceNumber; }
    public Instant getCollectedAt() { return collectedAt; }
    public User getCollectedBy() { return collectedBy; }
}
