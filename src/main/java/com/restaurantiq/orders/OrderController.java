package com.restaurantiq.orders;
import com.restaurantiq.shared.CurrentUser;
import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.List;
@RestController @RequestMapping("/api/v1/orders")
public class OrderController {
 private final OrderService service; public OrderController(OrderService service){this.service=service;}
 @PostMapping @PreAuthorize("hasAnyRole('OWNER','MANAGER','CASHIER')") OrderDtos.OrderResponse create(@AuthenticationPrincipal CurrentUser u,@Valid @RequestBody OrderDtos.CreateOrderRequest r){return service.create(u,r);}
 @GetMapping @PreAuthorize("hasAnyRole('OWNER','MANAGER','CASHIER','DEMO')") List<OrderDtos.OrderResponse> list(@AuthenticationPrincipal CurrentUser u){return service.list(u);}
}
