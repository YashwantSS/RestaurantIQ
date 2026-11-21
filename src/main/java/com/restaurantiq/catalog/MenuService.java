package com.restaurantiq.catalog;

import com.restaurantiq.shared.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.*;

@Service @Transactional
public class MenuService {
 private final CategoryRepository categories; private final MenuItemRepository items;
 private final com.restaurantiq.identity.BranchRepository branches;
 public MenuService(CategoryRepository categories,MenuItemRepository items,com.restaurantiq.identity.BranchRepository branches){this.categories=categories;this.items=items;this.branches=branches;}
 public MenuDtos.CategoryResponse createCategory(CurrentUser u,MenuDtos.CategoryRequest r){var c=categories.save(new MenuCategory(branchRef(u),r.name().trim(),r.sortOrder()));return category(c);}
 @Transactional(readOnly=true) public List<MenuDtos.CategoryResponse> categories(CurrentUser u){return categories.findByBranch_IdAndBranch_Organization_IdOrderBySortOrder(u.branchId(),u.organizationId()).stream().map(MenuService::category).toList();}
 public MenuDtos.ItemResponse createItem(CurrentUser u,MenuDtos.ItemRequest r){var c=categories.findByIdAndBranch_IdAndBranch_Organization_Id(r.categoryId(),u.branchId(),u.organizationId()).orElseThrow(()->ApiException.notFound("Menu category not found"));return item(items.save(new MenuItem(c,r.name().trim(),r.description(),r.price())));}
 @Transactional(readOnly=true) public List<MenuDtos.ItemResponse> items(CurrentUser u){return items.findByCategory_Branch_IdAndCategory_Branch_Organization_Id(u.branchId(),u.organizationId()).stream().map(MenuService::item).toList();}
 static MenuDtos.CategoryResponse category(MenuCategory c){return new MenuDtos.CategoryResponse(c.getId(),c.getName(),c.getSortOrder(),c.isActive());}
 static MenuDtos.ItemResponse item(MenuItem i){return new MenuDtos.ItemResponse(i.getId(),i.getCategory().getId(),i.getCategory().getName(),i.getName(),i.getDescription(),i.getPrice(),i.isAvailable());}
 private com.restaurantiq.identity.Branch branchRef(CurrentUser u){return branches.findByIdAndOrganization_Id(u.branchId(),u.organizationId()).orElseThrow(ApiException::forbidden);}
}
