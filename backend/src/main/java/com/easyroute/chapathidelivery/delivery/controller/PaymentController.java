package com.easyroute.chapathidelivery.delivery.controller;
import com.easyroute.chapathidelivery.common.dto.ApiModels.*;import com.easyroute.chapathidelivery.common.security.CurrentUserService;import com.easyroute.chapathidelivery.delivery.service.PaymentService;import jakarta.validation.Valid;import org.springframework.security.access.prepost.PreAuthorize;import org.springframework.security.core.annotation.AuthenticationPrincipal;import org.springframework.security.oauth2.jwt.Jwt;import org.springframework.web.bind.annotation.*;
@RestController @RequestMapping("/api/v1/orders/{orderId}/payments") public class PaymentController{
 private final PaymentService payments;private final CurrentUserService current;public PaymentController(PaymentService p,CurrentUserService c){payments=p;current=c;}
 @GetMapping public PaymentSummary list(@PathVariable long orderId,@AuthenticationPrincipal Jwt jwt){return payments.list(orderId,current.from(jwt));}
 @PostMapping @PreAuthorize("hasAnyRole('ADMIN','DELIVERY_STAFF')") public PaymentSummary collect(@PathVariable long orderId,@Valid @RequestBody PaymentRequest r,@AuthenticationPrincipal Jwt jwt){return payments.collect(orderId,r,current.from(jwt));}
}
