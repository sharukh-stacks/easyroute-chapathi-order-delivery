package com.easyroute.chapathidelivery.common.dto;

import com.easyroute.chapathidelivery.delivery.domain.PaymentMethod;
import com.easyroute.chapathidelivery.delivery.domain.DeliveryAttemptResult;
import com.easyroute.chapathidelivery.orders.domain.OrderStatus;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.*;
import java.util.List;

public final class ApiModels {
    private ApiModels() { }
    public record RegisterRequest(@Email @NotBlank String email, @NotBlank @Size(min=10,max=72) String password,
            @NotBlank @Size(max=120) String contactName,
            @NotBlank @Pattern(regexp="\\d{10}", message="Enter a valid 10-digit mobile number") String phone,
            @NotBlank @Size(max=160) String shopName, @NotBlank @Size(max=200) String addressLine1,
            @Size(max=200) String addressLine2, @NotBlank @Size(max=100) String city,
            @NotBlank @Size(max=20) String postalCode) { }
    public record LoginRequest(@Email @NotBlank String email, @NotBlank String password) { }
    public record AuthResponse(String token, long expiresInMinutes, String email, String role, String status) { }
    public record RegistrationResponse(long userId, String email, String status, String message) { }
    public record UserView(long id,String email,String role,String status,String contactName,String phone,
            Long customerId,String shopName,String requestedShopName,String requestedAddress,String requestedCity,String requestedPostalCode) { }
    public record CustomerShopView(long id,String shopName,String contactName,String phone,String addressLine1,String addressLine2,String city,String postalCode) { }
    public record DeliveryStaffView(long id,long userId,String email,String contactName,String phone) { }
    public record ShopUpdateRequest(@NotBlank @Size(max=160) String shopName,@NotBlank @Size(max=120) String contactName,
            @NotBlank @Size(max=32) String phone,@NotBlank @Size(max=200) String addressLine1,
            @Size(max=200) String addressLine2,@NotBlank @Size(max=100) String city,@NotBlank @Size(max=20) String postalCode) { }
    public record ApproveRequest(Long existingCustomerId) { }
    public record ChangePasswordRequest(@NotBlank String currentPassword, @NotBlank @Size(min=10,max=72) String newPassword) { }
    public record MessageResponse(String message) { }
    public record AccountView(long id,String email,String role,String status,String contactName,String shopName) { }
    public record PasswordResetResponse(long userId,String email,String temporaryPassword,String message) { }
    public record StaffCreateRequest(@Email @NotBlank String email,@NotBlank @Size(min=10,max=72) String password,
            @NotBlank String contactName,@NotBlank String phone) { }
    public record ProductRequest(@NotBlank @Size(max=40) String productCode,@NotBlank @Size(max=160) String name,
            @Size(max=1000) String description,@NotBlank @Size(max=160) String packetDescription,
            @NotNull @DecimalMin("0.00") @Digits(integer=10,fraction=2) BigDecimal pricePerPacket, boolean active) { }
    public record ProductView(long id,String productCode,String name,String description,String packetDescription,BigDecimal pricePerPacket,String currency,boolean active) { }
    public record OrderLineRequest(@NotNull Long productId,@Min(1) @Max(100000) int quantity) { }
    public record PlaceOrderRequest(@NotEmpty List<@NotNull OrderLineRequest> items) { }
    public record OrderView(long id,String orderNumber,Long customerId,String shopName,String contactName,String phone,
            String addressLine1,String addressLine2,String city,String postalCode,Instant placedAt,LocalDate expectedDeliveryDate,
            OrderStatus status,BigDecimal subtotal,BigDecimal totalAmount,String currency,List<OrderItemView> items) { }
    public record OrderItemView(long id,Long productId,String productCode,String productName,String packetDescription,
            int quantity,int deliveredQuantity,int cancelledQuantity,int remainingQuantity,BigDecimal unitPrice,BigDecimal lineTotal) { }
    public record StatusRequest(@NotNull OrderStatus status,@Size(max=500) String note) { }
    public record AssignRequest(@NotNull Long deliveryStaffId) { }
    public record DeliveryView(long id,long orderId,String orderNumber,long staffId,String staffName,String status,
            LocalDate expectedDeliveryDate,String shopName,String contactName,String phone,String address,String city,String postalCode,List<OrderItemView> items) { }
    public record AttemptLine(@NotNull Long orderItemId,@Min(0) int quantityDelivered) { }
    public record AttemptRequest(@NotNull DeliveryAttemptResult result,@Size(max=300) String failureReason,
            @Size(max=1000) String notes,@NotEmpty List<@NotNull AttemptLine> items) { }
    public record PaymentRequest(@NotNull @DecimalMin(value="0.01") @Digits(integer=10,fraction=2) BigDecimal amount,@NotNull PaymentMethod method,
            @Size(max=120) String referenceNumber,@Size(max=300) String notes) { }
    public record PaymentView(long id,BigDecimal amount,PaymentMethod method,String status,String referenceNumber,Instant collectedAt,String collectedBy) { }
    public record PaymentSummary(BigDecimal totalAmount,BigDecimal collected,BigDecimal outstanding,List<PaymentView> payments) { }
    public record SettingsRequest(@NotNull LocalTime cutoffTime,@NotBlank @Size(max=64) String timeZone) { }
    public record ClosedWeekdayRequest(@Min(1) @Max(7) int isoDayOfWeek,@Size(max=200) String reason) { }
    public record ClosedDateRequest(@NotNull LocalDate closedDate,@Size(max=200) String reason) { }
    public record SettingsView(LocalTime cutoffTime,String timeZone,List<Integer> nonDeliveryWeekdays,List<ClosedDateView> nonDeliveryDates) { }
    public record ClosedDateView(long id,LocalDate date,String reason) { }
    public record OrderingInfo(LocalTime cutoffTime,String timeZone,boolean open,LocalDate nextDeliveryDate,String message) { }
}
