package com.restaurantiq.payments;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;
public final class PaymentDtos {
 private PaymentDtos(){}
 public record CreateRequest(@NotNull @DecimalMin("0.01") @Digits(integer=10,fraction=2) BigDecimal amount,@NotNull PaymentMethod method,@Size(max=120) String reference){}
 public record Response(UUID id,UUID orderId,BigDecimal amount,String method,String reference,Instant paidAt){}
}
