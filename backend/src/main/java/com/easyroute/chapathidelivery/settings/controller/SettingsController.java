package com.easyroute.chapathidelivery.settings.controller;
import com.easyroute.chapathidelivery.common.dto.ApiModels.*;import com.easyroute.chapathidelivery.settings.service.BusinessSettingsService;import com.easyroute.chapathidelivery.common.security.CurrentUserService;import jakarta.validation.Valid;import org.springframework.security.access.prepost.PreAuthorize;import org.springframework.security.core.annotation.AuthenticationPrincipal;import org.springframework.security.oauth2.jwt.Jwt;import org.springframework.web.bind.annotation.*;
@RestController @RequestMapping("/api/v1") public class SettingsController{
 private final BusinessSettingsService service;private final CurrentUserService current;public SettingsController(BusinessSettingsService s,CurrentUserService c){service=s;current=c;}
 @GetMapping("/ordering-info") public OrderingInfo ordering(){return service.orderingInfo();}
 @GetMapping("/admin/settings") @PreAuthorize("hasRole('ADMIN')") public SettingsView get(){return service.get();}
 @PutMapping("/admin/settings") @PreAuthorize("hasRole('ADMIN')") public SettingsView update(@Valid @RequestBody SettingsRequest r,@AuthenticationPrincipal Jwt jwt){return service.update(r, current.from(jwt));}
 @PostMapping("/admin/settings/closed-weekdays") @PreAuthorize("hasRole('ADMIN')") public SettingsView weekday(@Valid @RequestBody ClosedWeekdayRequest r){return service.addWeekday(r);}
 @DeleteMapping("/admin/settings/closed-weekdays/{day}") @PreAuthorize("hasRole('ADMIN')") public void weekdayDelete(@PathVariable int day){service.removeWeekday(day);}
 @PostMapping("/admin/settings/closed-dates") @PreAuthorize("hasRole('ADMIN')") public SettingsView date(@Valid @RequestBody ClosedDateRequest r){return service.addDate(r);}
 @DeleteMapping("/admin/settings/closed-dates/{id}") @PreAuthorize("hasRole('ADMIN')") public void dateDelete(@PathVariable long id){service.removeDate(id);}
}
