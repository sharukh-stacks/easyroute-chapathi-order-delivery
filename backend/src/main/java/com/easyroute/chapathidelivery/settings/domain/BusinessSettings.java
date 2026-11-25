package com.easyroute.chapathidelivery.settings.domain;

import com.easyroute.chapathidelivery.user.domain.User;
import jakarta.persistence.*;
import java.time.Instant;
import java.time.LocalTime;

@Entity
@Table(name = "business_settings")
public class BusinessSettings {
    @Id
    private Short id;
    @Column(name = "cutoff_time", nullable = false)
    private LocalTime cutoffTime;
    @Column(name = "time_zone", nullable = false, length = 64)
    private String timeZone;
    @ManyToOne(fetch = FetchType.LAZY) @JoinColumn(name = "updated_by")
    private User updatedBy;
    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    protected BusinessSettings() { }
    public Short getId() { return id; }
    public LocalTime getCutoffTime() { return cutoffTime; }
    public String getTimeZone() { return timeZone; }
    public Instant getUpdatedAt() { return updatedAt; }
    public void update(LocalTime cutoff, String zone, User actor) {
        cutoffTime = cutoff;
        timeZone = zone;
        updatedBy = actor;
        updatedAt = Instant.now();
    }
}
