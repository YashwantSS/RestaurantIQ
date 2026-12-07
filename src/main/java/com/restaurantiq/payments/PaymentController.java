package com.restaurantiq.payments;
import com.restaurantiq.shared.CurrentUser;
import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.UUID;
@RestController @RequestMapping("/api/v1/orders/{orderId}/payments")
public class PaymentController {
 private final PaymentService service;public PaymentController(PaymentService service){this.service=service;}
 @PostMapping @PreAuthorize("hasAnyRole('OWNER','MANAGER','CASHIER')") PaymentDtos.Response record(@AuthenticationPrincipal CurrentUser u,@PathVariable UUID orderId,@Valid @RequestBody PaymentDtos.CreateRequest r){return service.record(u,orderId,r);}
}
