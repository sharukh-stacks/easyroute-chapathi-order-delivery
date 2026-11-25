package com.easyroute.chapathidelivery.user.domain;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "customers")
public class Customer {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "shop_name", nullable = false, length = 160)
    private String shopName;
    @Column(name = "contact_name", nullable = false, length = 120)
    private String contactName;
    @Column(nullable = false, length = 32)
    private String phone;
    @Column(name = "address_line_1", nullable = false, length = 200)
    private String addressLine1;
    @Column(name = "address_line_2", length = 200)
    private String addressLine2;
    @Column(nullable = false, length = 100)
    private String city;
    @Column(name = "postal_code", nullable = false, length = 20)
    private String postalCode;
    @Column(name = "created_at", nullable = false)
    private Instant createdAt = Instant.now();
    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt = Instant.now();

    protected Customer() { }

    public Customer(String shopName, String contactName, String phone, String addressLine1,
                    String addressLine2, String city, String postalCode) {
        this.shopName = shopName;
        this.contactName = contactName;
        this.phone = phone;
        this.addressLine1 = addressLine1;
        this.addressLine2 = addressLine2;
        this.city = city;
        this.postalCode = postalCode;
    }

    @PreUpdate
    void touch() { updatedAt = Instant.now(); }

    public Long getId() { return id; }
    public String getShopName() { return shopName; }
    public String getContactName() { return contactName; }
    public String getPhone() { return phone; }
    public String getAddressLine1() { return addressLine1; }
    public String getAddressLine2() { return addressLine2; }
    public String getCity() { return city; }
    public String getPostalCode() { return postalCode; }

    public void update(String shopName, String contactName, String phone, String addressLine1,
                       String addressLine2, String city, String postalCode) {
        this.shopName = shopName;
        this.contactName = contactName;
        this.phone = phone;
        this.addressLine1 = addressLine1;
        this.addressLine2 = addressLine2;
        this.city = city;
        this.postalCode = postalCode;
    }
}
