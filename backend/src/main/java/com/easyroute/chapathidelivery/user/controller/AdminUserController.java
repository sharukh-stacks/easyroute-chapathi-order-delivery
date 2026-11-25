package com.easyroute.chapathidelivery.user.controller;
import com.easyroute.chapathidelivery.common.dto.ApiModels.*;import com.easyroute.chapathidelivery.user.service.AdminUserService;import jakarta.validation.Valid;import org.springframework.web.bind.annotation.*;import java.util.List;
@RestController @RequestMapping("/api/v1/admin/users") public class AdminUserController{
 private final AdminUserService service;public AdminUserController(AdminUserService s){service=s;}
 @GetMapping("/pending") public List<UserView> pending(){return service.pending();}
 @GetMapping("/shops") public List<CustomerShopView> shops(){return service.shops();}
 @PutMapping("/shops/{id}") public CustomerShopView updateShop(@PathVariable long id,@Valid @RequestBody ShopUpdateRequest r){return service.updateShop(id,r);}
 @PostMapping("/{id}/approve") public UserView approve(@PathVariable long id,@RequestBody(required=false) ApproveRequest r){return service.approve(id,r);}
 @PostMapping("/{id}/reject") public void reject(@PathVariable long id){service.reject(id);}
 @GetMapping("/delivery-staff") public List<DeliveryStaffView> staff(){return service.listStaff();}
 @PostMapping("/delivery-staff") public UserView createStaff(@Valid @RequestBody StaffCreateRequest r){return service.createStaff(r);}
}
