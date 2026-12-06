package com.easyroute.chapathidelivery.user.controller;
import com.easyroute.chapathidelivery.common.dto.ApiModels.*;
import com.easyroute.chapathidelivery.user.service.AuthService;
import com.easyroute.chapathidelivery.user.repository.UserRepository;
import com.easyroute.chapathidelivery.common.exception.ApiException;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import jakarta.validation.Valid;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

@RestController @RequestMapping("/api/v1/auth")
public class AuthController {
    private final AuthService auth; private final UserRepository users;
    public AuthController(AuthService auth,UserRepository users){this.auth=auth;this.users=users;}
    @PostMapping("/register") public RegistrationResponse register(@Valid @RequestBody RegisterRequest request){return auth.register(request);}
    @PostMapping("/login") public AuthResponse login(@Valid @RequestBody LoginRequest request){return auth.login(request);}
    @PostMapping("/change-password") public MessageResponse changePassword(@AuthenticationPrincipal Jwt jwt,@Valid @RequestBody ChangePasswordRequest request){return auth.changePassword(users.findByEmailIgnoreCase(jwt.getSubject()).orElseThrow(()->new ApiException(HttpStatus.UNAUTHORIZED,"Account not found")),request);}
    @GetMapping("/me") public UserView me(@AuthenticationPrincipal Jwt jwt){return auth.profile(users.findByEmailIgnoreCase(jwt.getSubject()).orElseThrow(()->new ApiException(HttpStatus.UNAUTHORIZED,"Account not found")));}
}
