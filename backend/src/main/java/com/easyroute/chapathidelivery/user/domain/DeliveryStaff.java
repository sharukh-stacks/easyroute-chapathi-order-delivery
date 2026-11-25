package com.easyroute.chapathidelivery.user.domain;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "delivery_staff")
public class DeliveryStaff {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @OneToOne(fetch = FetchType.LAZY, optional = false) @JoinColumn(name = "user_id", unique = true)
    private User user;
    @Column(nullable = false)
    private boolean active = true;
    @Column(name = "created_at", nullable = false)
    private Instant createdAt = Instant.now();

    protected DeliveryStaff() { }
    public DeliveryStaff(User user) { this.user = user; }
    public Long getId() { return id; }
    public User getUser() { return user; }
    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }
}
