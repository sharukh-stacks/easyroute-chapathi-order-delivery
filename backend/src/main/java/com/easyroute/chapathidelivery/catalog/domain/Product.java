package com.easyroute.chapathidelivery.catalog.domain;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "products")
public class Product {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "product_code", nullable = false, unique = true, length = 40)
    private String productCode;
    @Column(nullable = false, length = 160)
    private String name;
    @Column(length = 1000)
    private String description;
    @Column(name = "packet_description", nullable = false, length = 160)
    private String packetDescription;
    @Column(name = "price_per_packet", nullable = false, precision = 12, scale = 2)
    private BigDecimal pricePerPacket;
    @Column(nullable = false, length = 3)
    private String currency = "INR";
    @Column(nullable = false)
    private boolean active = true;
    @Column(name = "created_at", nullable = false)
    private Instant createdAt = Instant.now();
    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt = Instant.now();
    @Version
    private long version;

    protected Product() { }
    public Product(String code, String name, String description, String packetDescription, BigDecimal price) {
        update(code, name, description, packetDescription, price, true);
    }
    public void update(String code, String name, String description, String packetDescription, BigDecimal price, boolean active) {
        productCode = code.trim().toUpperCase();
        this.name = name.trim();
        this.description = description;
        this.packetDescription = packetDescription.trim();
        pricePerPacket = price;
        this.active = active;
        updatedAt = Instant.now();
    }
    public void setActive(boolean active) { this.active = active; updatedAt = Instant.now(); }
    public Long getId() { return id; }
    public String getProductCode() { return productCode; }
    public String getName() { return name; }
    public String getDescription() { return description; }
    public String getPacketDescription() { return packetDescription; }
    public BigDecimal getPricePerPacket() { return pricePerPacket; }
    public String getCurrency() { return currency; }
    public boolean isActive() { return active; }
}
