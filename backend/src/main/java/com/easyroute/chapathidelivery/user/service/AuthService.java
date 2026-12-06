package com.easyroute.chapathidelivery.user.service;
import com.easyroute.chapathidelivery.common.dto.ApiModels.*;
import com.easyroute.chapathidelivery.user.domain.User;
public interface AuthService {
    RegistrationResponse register(RegisterRequest request);
    AuthResponse login(LoginRequest request);
    UserView profile(User user);
    MessageResponse changePassword(User user, ChangePasswordRequest request);
}
