package com.restaurantiq.analytics;
import com.restaurantiq.shared.CurrentUser;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.time.*;
@RestController @RequestMapping("/api/v1/analytics")
public class AnalyticsController {
 private final AnalyticsService service;public AnalyticsController(AnalyticsService service){this.service=service;}
 @GetMapping("/daily-overview") @PreAuthorize("hasAnyRole('OWNER','MANAGER','CASHIER','DEMO')") AnalyticsDtos.DailyOverview daily(@AuthenticationPrincipal CurrentUser u,@RequestParam(required=false) @DateTimeFormat(iso=DateTimeFormat.ISO.DATE) LocalDate date,@RequestParam(defaultValue="UTC") String timezone){
  ZoneId zone;try{zone=ZoneId.of(timezone);}catch(DateTimeException ex){throw com.restaurantiq.shared.ApiException.badRequest("Unknown timezone");}
  return service.overview(u,date==null?LocalDate.now(zone):date,zone);
 }
}
