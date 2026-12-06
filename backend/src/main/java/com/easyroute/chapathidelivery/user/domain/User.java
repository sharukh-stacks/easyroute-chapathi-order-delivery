package com.easyroute.chapathidelivery.user.domain;

import jakarta.persistence.*;
import java.time.Instant;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import java.util.Collection;
import java.util.List;

@Entity
@Table(name = "users")
public class User implements UserDetails {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false, length = 254)
    private String email;
    @Column(name = "password_hash", nullable = false, length = 100)
    private String passwordHash;
    @Enumerated(EnumType.STRING) @Column(nullable = false, length = 32)
    private UserRole role;
    @Enumerated(EnumType.STRING) @Column(name = "account_status", nullable = false, length = 32)
    private AccountStatus accountStatus;
    @ManyToOne(fetch = FetchType.LAZY) @JoinColumn(name = "customer_id")
    private Customer customer;
    @Column(name = "contact_name", nullable = false, length = 120)
    private String contactName;
    @Column(nullable = false, length = 32)
    private String phone;
    @Column(name = "requested_shop_name", length = 160)
    private String requestedShopName;
    @Column(name = "requested_address_line_1", length = 200)
    private String requestedAddressLine1;
    @Column(name = "requested_address_line_2", length = 200)
    private String requestedAddressLine2;
    @Column(name = "requested_city", length = 100)
    private String requestedCity;
    @Column(name = "requested_postal_code", length = 20)
    private String requestedPostalCode;
    @Column(name = "created_at", nullable = false)
    private Instant createdAt = Instant.now();
    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt = Instant.now();

    protected User() { }

    public User(String email, String passwordHash, UserRole role, AccountStatus status,
                String contactName, String phone) {
        this.email = email.toLowerCase().trim();
        this.passwordHash = passwordHash;
        this.role = role;
        this.accountStatus = status;
        this.contactName = contactName;
        this.phone = phone;
    }

    public void setRequestedShop(String name, String line1, String line2, String city, String postalCode) {
        requestedShopName = name;
        requestedAddressLine1 = line1;
        requestedAddressLine2 = line2;
        requestedCity = city;
        requestedPostalCode = postalCode;
    }

    public void approve(Customer customer) {
        this.customer = customer;
        this.accountStatus = AccountStatus.ACTIVE;
    }

    public void setAccountStatus(AccountStatus accountStatus) { this.accountStatus = accountStatus; }
    public void changePasswordHash(String newPasswordHash) {
        this.passwordHash = newPasswordHash;
        this.updatedAt = Instant.now();
    }
    public Long getId() { return id; }
    public String getEmail() { return email; }
    public String getPasswordHash() { return passwordHash; }
    public UserRole getRole() { return role; }
    public AccountStatus getAccountStatus() { return accountStatus; }
    public Customer getCustomer() { return customer; }
    public String getContactName() { return contactName; }
    public String getPhone() { return phone; }
    public String getRequestedShopName() { return requestedShopName; }
    public String getRequestedAddressLine1() { return requestedAddressLine1; }
    public String getRequestedAddressLine2() { return requestedAddressLine2; }
    public String getRequestedCity() { return requestedCity; }
    public String getRequestedPostalCode() { return requestedPostalCode; }

    @Override public Collection<? extends GrantedAuthority> getAuthorities() {
        return List.of(new SimpleGrantedAuthority("ROLE_" + role.name()));
    }
    @Override public String getUsername() { return email; }
    @Override public String getPassword() { return passwordHash; }
    @Override public boolean isAccountNonExpired() { return true; }
    @Override public boolean isAccountNonLocked() { return accountStatus != AccountStatus.DISABLED; }
    @Override public boolean isCredentialsNonExpired() { return true; }
    @Override public boolean isEnabled() { return accountStatus == AccountStatus.ACTIVE; }
}
