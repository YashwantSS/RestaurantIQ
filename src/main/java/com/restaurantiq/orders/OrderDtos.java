package com.restaurantiq.orders;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.*;
public final class OrderDtos {
 private OrderDtos(){}
 public record CreateOrderRequest(@NotEmpty List<@Valid LineRequest> items,@DecimalMin("0.00") @DecimalMax("100.00") @Digits(integer=3,fraction=2) BigDecimal taxRate){public CreateOrderRequest{if(taxRate==null)taxRate=BigDecimal.ZERO;}}
 public record LineRequest(@NotNull UUID menuItemId,@Min(1) @Max(99) int quantity){}
 public record LineResponse(UUID menuItemId,String name,int quantity,BigDecimal unitPrice,BigDecimal lineTotal){}
 public record OrderResponse(UUID id,String currency,BigDecimal subtotal,BigDecimal tax,BigDecimal total,OrderStatus status,Instant createdAt,List<LineResponse> items){}
}
