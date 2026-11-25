package com.easyroute.chapathidelivery.delivery.controller;
import com.easyroute.chapathidelivery.common.dto.ApiModels.*;import com.easyroute.chapathidelivery.common.security.CurrentUserService;import com.easyroute.chapathidelivery.delivery.service.DeliveryService;import jakarta.validation.Valid;import org.springframework.security.access.prepost.PreAuthorize;import org.springframework.security.core.annotation.AuthenticationPrincipal;import org.springframework.security.oauth2.jwt.Jwt;import org.springframework.web.bind.annotation.*;import java.util.List;
@RestController @RequestMapping("/api/v1") public class DeliveryController{
 private final DeliveryService service;private final CurrentUserService current;public DeliveryController(DeliveryService s,CurrentUserService c){service=s;current=c;}
 @PostMapping("/admin/orders/{id}/delivery") @PreAuthorize("hasRole('ADMIN')") public DeliveryView assign(@PathVariable long id,@Valid @RequestBody AssignRequest r,@AuthenticationPrincipal Jwt jwt){return service.assign(id,r.deliveryStaffId(),current.from(jwt));}
 @PutMapping("/admin/orders/{id}/delivery") @PreAuthorize("hasRole('ADMIN')") public DeliveryView reassign(@PathVariable long id,@Valid @RequestBody AssignRequest r,@AuthenticationPrincipal Jwt jwt){return service.reassign(id,r.deliveryStaffId(),current.from(jwt));}
 @GetMapping("/admin/deliveries") @PreAuthorize("hasRole('ADMIN')") public List<DeliveryView> all(){return service.all();}
 @GetMapping("/delivery/assignments") public List<DeliveryView> mine(@AuthenticationPrincipal Jwt jwt){return service.mine(current.from(jwt));}
 @GetMapping("/delivery/orders/{id}") public DeliveryView detail(@PathVariable long id,@AuthenticationPrincipal Jwt jwt){return service.detail(id,current.from(jwt));}
 @PostMapping("/delivery/orders/{id}/start") public DeliveryView start(@PathVariable long id,@AuthenticationPrincipal Jwt jwt){return service.start(id,current.from(jwt));}
 @PostMapping("/delivery/orders/{id}/attempts") public DeliveryView attempt(@PathVariable long id,@Valid @RequestBody AttemptRequest r,@AuthenticationPrincipal Jwt jwt){return service.attempt(id,r,current.from(jwt));}
}
