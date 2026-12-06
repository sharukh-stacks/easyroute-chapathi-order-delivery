package com.easyroute.chapathidelivery.user.service;
import com.easyroute.chapathidelivery.common.dto.ApiModels.*;import com.easyroute.chapathidelivery.user.domain.User;import java.util.List;
public interface AdminUserService{List<UserView> pending();List<CustomerShopView> shops();CustomerShopView updateShop(long id,ShopUpdateRequest request);UserView approve(long id,ApproveRequest request);void reject(long id);UserView createStaff(StaffCreateRequest request);List<DeliveryStaffView> listStaff();List<AccountView> accounts();PasswordResetResponse resetPassword(long id,String adminEmail);}
