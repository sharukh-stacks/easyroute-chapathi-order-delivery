package com.easyroute.chapathidelivery.orders.controller;
import com.easyroute.chapathidelivery.common.dto.ApiModels.*;import com.easyroute.chapathidelivery.common.security.CurrentUserService;import com.easyroute.chapathidelivery.orders.service.OrderService;import jakarta.validation.Valid;import org.springframework.security.access.prepost.PreAuthorize;import org.springframework.security.oauth2.jwt.Jwt;import org.springframework.security.core.annotation.AuthenticationPrincipal;import org.springframework.web.bind.annotation.*;import java.util.List;
@RestController @RequestMapping("/api/v1") public class OrderController{
 private final OrderService service;private final CurrentUserService current;public OrderController(OrderService s,CurrentUserService c){service=s;current=c;}
 @PostMapping("/orders") @PreAuthorize("hasRole('CUSTOMER')") public OrderView place(@Valid @RequestBody PlaceOrderRequest r,@AuthenticationPrincipal Jwt jwt){return service.place(r,current.from(jwt));}
 @GetMapping("/orders") @PreAuthorize("hasRole('CUSTOMER')") public List<OrderView> mine(@AuthenticationPrincipal Jwt jwt){return service.mine(current.from(jwt));}
 @GetMapping("/orders/{id}") public OrderView get(@PathVariable long id,@AuthenticationPrincipal Jwt jwt){return service.get(id,current.from(jwt),false);}
 @PostMapping("/orders/{id}/cancel") @PreAuthorize("hasRole('CUSTOMER')") public OrderView cancel(@PathVariable long id,@AuthenticationPrincipal Jwt jwt){return service.cancel(id,current.from(jwt));}
 @PostMapping("/orders/{id}/cancel-remainder") @PreAuthorize("hasRole('CUSTOMER')") public OrderView cancelRemainder(@PathVariable long id,@AuthenticationPrincipal Jwt jwt){return service.cancelRemainder(id,current.from(jwt));}
 @GetMapping("/admin/orders") @PreAuthorize("hasRole('ADMIN')") public List<OrderView> all(){return service.all();}
 @GetMapping("/admin/orders/{id}") @PreAuthorize("hasRole('ADMIN')") public OrderView adminGet(@PathVariable long id,@AuthenticationPrincipal Jwt jwt){return service.get(id,current.from(jwt),true);}
 @PatchMapping("/admin/orders/{id}/status") @PreAuthorize("hasRole('ADMIN')") public OrderView status(@PathVariable long id,@Valid @RequestBody StatusRequest r,@AuthenticationPrincipal Jwt jwt){return service.changeStatus(id,r.status(),r.note(),current.from(jwt));}
}
