package com.easyroute.chapathidelivery.delivery.domain;

import com.easyroute.chapathidelivery.user.domain.DeliveryStaff;
import jakarta.persistence.*;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "delivery_attempts")
public class DeliveryAttempt {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(fetch = FetchType.LAZY, optional = false) @JoinColumn(name = "delivery_id")
    private Delivery delivery;
    @Column(name = "attempt_number", nullable = false)
    private int attemptNumber;
    @ManyToOne(fetch = FetchType.LAZY, optional = false) @JoinColumn(name = "staff_id")
    private DeliveryStaff staff;
    @Enumerated(EnumType.STRING) @Column(nullable = false, length = 24)
    private DeliveryAttemptResult result;
    @Column(name = "failure_reason", length = 300)
    private String failureReason;
    @Column(length = 1000)
    private String notes;
    @Column(name = "started_at", nullable = false)
    private Instant startedAt;
    @Column(name = "completed_at", nullable = false)
    private Instant completedAt;
    @OneToMany(mappedBy = "attempt", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<DeliveryAttemptItem> items = new ArrayList<>();

    protected DeliveryAttempt() { }
    public DeliveryAttempt(Delivery delivery, int number, DeliveryStaff staff, DeliveryAttemptResult result,
                           String reason, String notes, Instant started, Instant completed) {
        this.delivery = delivery; this.attemptNumber = number; this.staff = staff; this.result = result;
        this.failureReason = reason; this.notes = notes; this.startedAt = started; this.completedAt = completed;
    }
    public void addItem(DeliveryAttemptItem item) { items.add(item); item.setAttempt(this); }
    public Long getId() { return id; }
}
