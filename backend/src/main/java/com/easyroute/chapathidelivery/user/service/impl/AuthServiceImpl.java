package com.easyroute.chapathidelivery.user.service.impl;

import com.easyroute.chapathidelivery.common.dto.ApiModels.*;
import com.easyroute.chapathidelivery.common.exception.ApiException;
import com.easyroute.chapathidelivery.security.JwtService;
import com.easyroute.chapathidelivery.user.domain.*;
import com.easyroute.chapathidelivery.user.repository.UserRepository;
import com.easyroute.chapathidelivery.user.service.AuthService;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.*;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthServiceImpl implements AuthService {
    private final UserRepository users; private final PasswordEncoder passwords;
    private final AuthenticationManager authentication; private final JwtService jwt;
    public AuthServiceImpl(UserRepository users,PasswordEncoder passwords,AuthenticationManager authentication,JwtService jwt){this.users=users;this.passwords=passwords;this.authentication=authentication;this.jwt=jwt;}
    @Override @Transactional
    public RegistrationResponse register(RegisterRequest r){
        if(users.existsByEmailIgnoreCase(r.email())) throw new ApiException(HttpStatus.CONFLICT,"That email is already registered");
        User user=new User(r.email(),passwords.encode(r.password()),UserRole.CUSTOMER,AccountStatus.PENDING_APPROVAL,r.contactName().trim(),r.phone().trim());
        user.setRequestedShop(r.shopName().trim(),r.addressLine1().trim(),r.addressLine2(),r.city().trim(),r.postalCode().trim());
        users.save(user); return new RegistrationResponse(user.getId(),user.getEmail(),user.getAccountStatus().name(),"Registration received. An administrator must approve the account before sign-in.");
    }
    @Override public AuthResponse login(LoginRequest r){
        try { authentication.authenticate(new UsernamePasswordAuthenticationToken(r.email().trim().toLowerCase(),r.password())); }
        catch (AuthenticationException ex) { throw new ApiException(HttpStatus.UNAUTHORIZED,"Invalid credentials or account is not active"); }
        User user=users.findByEmailIgnoreCase(r.email()).orElseThrow(()->new ApiException(HttpStatus.UNAUTHORIZED,"Invalid credentials"));
        return new AuthResponse(jwt.createToken(user),jwt.getExpirationMinutes(),user.getEmail(),user.getRole().name(),user.getAccountStatus().name());
    }
    @Override @Transactional
    public MessageResponse changePassword(User signedIn, ChangePasswordRequest r){
        User user=users.findById(signedIn.getId()).orElseThrow(()->new ApiException(HttpStatus.UNAUTHORIZED,"Account not found"));
        if(!passwords.matches(r.currentPassword(),user.getPasswordHash())) throw new ApiException(HttpStatus.BAD_REQUEST,"Current password is incorrect");
        if(user.getRole()==UserRole.ADMIN&&r.newPassword().length()<12) throw new ApiException(HttpStatus.BAD_REQUEST,"Administrator passwords must be at least 12 characters");
        user.changePasswordHash(passwords.encode(r.newPassword()));
        return new MessageResponse("Password changed. Use your new password the next time you sign in.");
    }
    @Override @Transactional(readOnly=true) public UserView profile(User user){
        Customer c=user.getCustomer(); return new UserView(user.getId(),user.getEmail(),user.getRole().name(),user.getAccountStatus().name(),user.getContactName(),user.getPhone(),c==null?null:c.getId(),c==null?null:c.getShopName(),user.getRequestedShopName(),c==null?user.getRequestedAddressLine1():c.getAddressLine1(),c==null?user.getRequestedCity():c.getCity(),c==null?user.getRequestedPostalCode():c.getPostalCode());
    }
}
