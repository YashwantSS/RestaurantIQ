package com.restaurantiq.orders;

import com.restaurantiq.catalog.*;
import com.restaurantiq.identity.*;
import com.restaurantiq.shared.CurrentUser;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.math.BigDecimal;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class OrderServiceTest {
 private OrderRepository orders; private MenuItemRepository items; private UserRepository users; private BranchRepository branches; private OrderService service;
 private final UUID orgId=UUID.randomUUID(),branchId=UUID.randomUUID(),userId=UUID.randomUUID(),itemId=UUID.randomUUID();
 private CurrentUser principal;

 @BeforeEach void setUp(){
  orders=mock(OrderRepository.class);items=mock(MenuItemRepository.class);users=mock(UserRepository.class);branches=mock(BranchRepository.class);
  service=new OrderService(orders,items,users,branches);principal=new CurrentUser(userId,orgId,branchId,"owner@example.test","OWNER");
  var branch=mock(Branch.class);var organization=mock(Organization.class);when(branch.getOrganization()).thenReturn(organization);when(branch.getId()).thenReturn(branchId);when(organization.getId()).thenReturn(orgId);
  when(branches.findByIdAndOrganization_Id(branchId,orgId)).thenReturn(Optional.of(branch));
  var user=mock(AppUser.class);when(user.getOrganization()).thenReturn(organization);when(user.getBranch()).thenReturn(branch);when(user.isActive()).thenReturn(true);
  when(users.findById(userId)).thenReturn(Optional.of(user));
  var category=mock(MenuCategory.class);when(category.isActive()).thenReturn(true);
  var item=mock(MenuItem.class);when(item.getPrice()).thenReturn(new BigDecimal("12.50"));when(item.getName()).thenReturn("Burger");when(item.getId()).thenReturn(itemId);when(item.getCategory()).thenReturn(category);when(item.isAvailable()).thenReturn(true);
  when(items.findByIdAndCategory_Branch_IdAndCategory_Branch_Organization_Id(itemId,branchId,orgId)).thenReturn(Optional.of(item));
  when(orders.save(any(RestaurantOrder.class))).thenAnswer(inv->inv.getArgument(0));
 }

 @Test void createsOrderUsingSavedMenuPriceAndCalculatedTax(){
  var request=new OrderDtos.CreateOrderRequest(List.of(new OrderDtos.LineRequest(itemId,2)),new BigDecimal("5"));
  var response=service.create(principal,request);
  assertEquals(new BigDecimal("25.00"),response.subtotal());
  assertEquals(new BigDecimal("1.25"),response.tax());
  assertEquals(new BigDecimal("26.25"),response.total());
  assertEquals(new BigDecimal("12.50"),response.items().getFirst().unitPrice());
  verify(items).findByIdAndCategory_Branch_IdAndCategory_Branch_Organization_Id(itemId,branchId,orgId);
 }

 @Test void rejectsItemOutsideTheAuthenticatedBranch(){
  when(items.findByIdAndCategory_Branch_IdAndCategory_Branch_Organization_Id(itemId,branchId,orgId)).thenReturn(Optional.empty());
  var request=new OrderDtos.CreateOrderRequest(List.of(new OrderDtos.LineRequest(itemId,1)),BigDecimal.ZERO);
  assertThrows(com.restaurantiq.shared.ApiException.class,()->service.create(principal,request));
  verify(orders,never()).save(any());
 }
}
