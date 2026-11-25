package com.easyroute.chapathidelivery.orders.domain;

import com.easyroute.chapathidelivery.user.domain.Customer;
import com.easyroute.chapathidelivery.user.domain.User;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "orders")
public class CustomerOrder {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "order_number", nullable = false, unique = true, length = 40)
    private String orderNumber;
    @ManyToOne(fetch = FetchType.LAZY, optional = false) @JoinColumn(name = "customer_id")
    private Customer customer;
    @ManyToOne(fetch = FetchType.LAZY, optional = false) @JoinColumn(name = "placed_by_user_id")
    private User placedBy;
    @Column(name = "placed_at", nullable = false)
    private Instant placedAt;
    @Column(name = "expected_delivery_date", nullable = false)
    private LocalDate expectedDeliveryDate;
    @Enumerated(EnumType.STRING) @Column(nullable = false, length = 32)
    private OrderStatus status;
    @Column(name = "shop_name_snapshot", nullable = false, length = 160)
    private String shopNameSnapshot;
    @Column(name = "contact_name_snapshot", nullable = false, length = 120)
    private String contactNameSnapshot;
    @Column(name = "phone_snapshot", nullable = false, length = 32)
    private String phoneSnapshot;
    @Column(name = "address_line_1_snapshot", nullable = false, length = 200)
    private String addressLine1Snapshot;
    @Column(name = "address_line_2_snapshot", length = 200)
    private String addressLine2Snapshot;
    @Column(name = "city_snapshot", nullable = false, length = 100)
    private String citySnapshot;
    @Column(name = "postal_code_snapshot", nullable = false, length = 20)
    private String postalCodeSnapshot;
    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal subtotal;
    @Column(name = "total_amount", nullable = false, precision = 12, scale = 2)
    private BigDecimal totalAmount;
    @Column(nullable = false, length = 3)
    private String currency = "INR";
    @Column(name = "created_at", nullable = false)
    private Instant createdAt = Instant.now();
    @Version
    private long version;
    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<OrderItem> items = new ArrayList<>();

    protected CustomerOrder() { }
    public CustomerOrder(String orderNumber, Customer customer, User placedBy, LocalDate deliveryDate,
                         BigDecimal total) {
        this.orderNumber = orderNumber;
        this.customer = customer;
        this.placedBy = placedBy;
        this.placedAt = Instant.now();
        this.expectedDeliveryDate = deliveryDate;
        this.status = OrderStatus.PLACED;
        this.shopNameSnapshot = customer.getShopName();
        this.contactNameSnapshot = customer.getContactName();
        this.phoneSnapshot = customer.getPhone();
        this.addressLine1Snapshot = customer.getAddressLine1();
        this.addressLine2Snapshot = customer.getAddressLine2();
        this.citySnapshot = customer.getCity();
        this.postalCodeSnapshot = customer.getPostalCode();
        this.subtotal = total;
        this.totalAmount = total;
    }
    public void addItem(OrderItem item) { items.add(item); item.setOrder(this); }
    public void setStatus(OrderStatus status) { this.status = status; }
    public void setTotal(java.math.BigDecimal total) { this.subtotal = total; this.totalAmount = total; }
    public Long getId() { return id; }
    public String getOrderNumber() { return orderNumber; }
    public Customer getCustomer() { return customer; }
    public User getPlacedBy() { return placedBy; }
    public Instant getPlacedAt() { return placedAt; }
    public LocalDate getExpectedDeliveryDate() { return expectedDeliveryDate; }
    public OrderStatus getStatus() { return status; }
    public String getShopNameSnapshot() { return shopNameSnapshot; }
    public String getContactNameSnapshot() { return contactNameSnapshot; }
    public String getPhoneSnapshot() { return phoneSnapshot; }
    public String getAddressLine1Snapshot() { return addressLine1Snapshot; }
    public String getAddressLine2Snapshot() { return addressLine2Snapshot; }
    public String getCitySnapshot() { return citySnapshot; }
    public String getPostalCodeSnapshot() { return postalCodeSnapshot; }
    public BigDecimal getSubtotal() { return subtotal; }
    public BigDecimal getTotalAmount() { return totalAmount; }
    public String getCurrency() { return currency; }
    public List<OrderItem> getItems() { return items; }
}
