package com.restaurantiq.catalog;

import com.restaurantiq.shared.CurrentUser;
import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.ResponseEntity;
import java.util.List;

@RestController @RequestMapping("/api/v1")
public class MenuController {
 private final MenuService service; public MenuController(MenuService service){this.service=service;}
 @GetMapping("/menu/categories") @PreAuthorize("hasAnyRole('OWNER','MANAGER','CASHIER','DEMO')") List<MenuDtos.CategoryResponse> categories(@AuthenticationPrincipal CurrentUser u){return service.categories(u);}
 @PostMapping("/menu/categories") @PreAuthorize("hasAnyRole('OWNER','MANAGER')") MenuDtos.CategoryResponse category(@AuthenticationPrincipal CurrentUser u,@Valid @RequestBody MenuDtos.CategoryRequest r){return service.createCategory(u,r);}
 @GetMapping("/menu/items") @PreAuthorize("hasAnyRole('OWNER','MANAGER','CASHIER','DEMO')") List<MenuDtos.ItemResponse> items(@AuthenticationPrincipal CurrentUser u){return service.items(u);}
 @PostMapping("/menu/items") @PreAuthorize("hasAnyRole('OWNER','MANAGER')") MenuDtos.ItemResponse item(@AuthenticationPrincipal CurrentUser u,@Valid @RequestBody MenuDtos.ItemRequest r){return service.createItem(u,r);}
 @PutMapping("/menu/items/{itemId}") @PreAuthorize("hasAnyRole('OWNER','MANAGER')") MenuDtos.ItemResponse updateItem(@AuthenticationPrincipal CurrentUser u,@PathVariable java.util.UUID itemId,@Valid @RequestBody MenuDtos.ItemUpdateRequest r){return service.updateItem(u,itemId,r);}
 @DeleteMapping("/menu/items/{itemId}") @PreAuthorize("hasAnyRole('OWNER','MANAGER')") ResponseEntity<Void> archiveItem(@AuthenticationPrincipal CurrentUser u,@PathVariable java.util.UUID itemId){service.archiveItem(u,itemId);return ResponseEntity.noContent().build();}
}
