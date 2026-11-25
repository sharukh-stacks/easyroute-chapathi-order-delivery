package com.easyroute.chapathidelivery.orders.domain;

import com.easyroute.chapathidelivery.catalog.domain.Product;
import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "order_items")
public class OrderItem {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(fetch = FetchType.LAZY, optional = false) @JoinColumn(name = "order_id")
    private CustomerOrder order;
    @ManyToOne(fetch = FetchType.LAZY, optional = false) @JoinColumn(name = "product_id")
    private Product product;
    @Column(name = "product_code_snapshot", nullable = false, length = 40)
    private String productCodeSnapshot;
    @Column(name = "product_name_snapshot", nullable = false, length = 160)
    private String productNameSnapshot;
    @Column(name = "packet_description_snapshot", nullable = false, length = 160)
    private String packetDescriptionSnapshot;
    @Column(nullable = false)
    private int quantity;
    @Column(name = "delivered_quantity", nullable = false)
    private int deliveredQuantity;
    @Column(name = "cancelled_quantity", nullable = false)
    private int cancelledQuantity;
    @Column(name = "unit_price_at_order", nullable = false, precision = 12, scale = 2)
    private BigDecimal unitPriceAtOrder;
    @Column(name = "line_total", nullable = false, precision = 12, scale = 2)
    private BigDecimal lineTotal;

    protected OrderItem() { }
    public OrderItem(Product product, int quantity) {
        this.product = product;
        this.productCodeSnapshot = product.getProductCode();
        this.productNameSnapshot = product.getName();
        this.packetDescriptionSnapshot = product.getPacketDescription();
        this.quantity = quantity;
        this.unitPriceAtOrder = product.getPricePerPacket();
        this.lineTotal = unitPriceAtOrder.multiply(BigDecimal.valueOf(quantity));
    }
    void setOrder(CustomerOrder order) { this.order = order; }
    public int getRemainingQuantity() { return quantity - deliveredQuantity - cancelledQuantity; }
    public void recordDelivered(int quantity) {
        if (quantity < 0 || quantity > getRemainingQuantity()) throw new IllegalArgumentException("Delivered quantity exceeds the outstanding quantity");
        deliveredQuantity += quantity;
    }
    public void cancelRemaining() { cancelledQuantity = quantity - deliveredQuantity; }
    public Long getId() { return id; }
    public Product getProduct() { return product; }
    public String getProductCodeSnapshot() { return productCodeSnapshot; }
    public String getProductNameSnapshot() { return productNameSnapshot; }
    public String getPacketDescriptionSnapshot() { return packetDescriptionSnapshot; }
    public int getQuantity() { return quantity; }
    public int getDeliveredQuantity() { return deliveredQuantity; }
    public int getCancelledQuantity() { return cancelledQuantity; }
    public BigDecimal getUnitPriceAtOrder() { return unitPriceAtOrder; }
    public BigDecimal getLineTotal() { return lineTotal; }
}
