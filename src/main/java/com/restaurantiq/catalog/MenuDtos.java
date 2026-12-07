package com.restaurantiq.catalog;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.util.UUID;
public final class MenuDtos {
 private MenuDtos(){}
 public record CategoryRequest(@NotBlank @Size(max=100) String name,@Min(0) int sortOrder){}
 public record CategoryResponse(UUID id,String name,int sortOrder,boolean active){}
 public record ItemRequest(@NotNull UUID categoryId,@NotBlank @Size(max=120) String name,@Size(max=500) String description,@NotNull @DecimalMin("0.01") @Digits(integer=10,fraction=2) BigDecimal price){}
 public record ItemUpdateRequest(@NotNull UUID categoryId,@NotBlank @Size(max=120) String name,@Size(max=500) String description,@NotNull @DecimalMin("0.01") @Digits(integer=10,fraction=2) BigDecimal price,boolean available){}
 public record ItemResponse(UUID id,UUID categoryId,String categoryName,String name,String description,BigDecimal price,boolean available){}
}
