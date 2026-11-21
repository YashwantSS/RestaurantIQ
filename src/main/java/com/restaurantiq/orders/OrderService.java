package com.restaurantiq.orders;

import com.restaurantiq.catalog.*;
import com.restaurantiq.identity.*;
import com.restaurantiq.shared.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.*;
import java.util.*;

@Service @Transactional
public class OrderService {
 private final OrderRepository orders; private final MenuItemRepository items; private final UserRepository users; private final BranchRepository branches;
 public OrderService(OrderRepository orders,MenuItemRepository items,UserRepository users,BranchRepository branches){this.orders=orders;this.items=items;this.users=users;this.branches=branches;}
 public OrderDtos.OrderResponse create(CurrentUser u,OrderDtos.CreateOrderRequest request){
  var branch=branches.findByIdAndOrganization_Id(u.branchId(),u.organizationId()).orElseThrow(ApiException::forbidden);
  var user=users.findById(u.userId()).filter(x->x.getOrganization().getId().equals(u.organizationId())&&x.getBranch().getId().equals(u.branchId())&&x.isActive()).orElseThrow(ApiException::forbidden);
  BigDecimal subtotal=BigDecimal.ZERO; var lines=new ArrayList<OrderLine>();
  for(var requested:request.items()){
   var item=items.findByIdAndCategory_Branch_IdAndCategory_Branch_Organization_Id(requested.menuItemId(),u.branchId(),u.organizationId()).orElseThrow(()->ApiException.notFound("Menu item not found"));
   if(!item.isAvailable()||!item.getCategory().isActive())throw ApiException.badRequest("Menu item is unavailable: "+item.getName());
   var line=new OrderLine(item,requested.quantity(),item.getPrice());lines.add(line);subtotal=subtotal.add(line.getLineTotal());
  }
  BigDecimal tax=subtotal.multiply(request.taxRate()).divide(BigDecimal.valueOf(100),2,RoundingMode.HALF_UP);
  var order=new RestaurantOrder(branch.getOrganization(),branch,user,branch.getCurrency(),subtotal,tax,subtotal.add(tax));lines.forEach(order::addLine);
  return response(orders.save(order));
 }
 @Transactional(readOnly=true) public List<OrderDtos.OrderResponse> list(CurrentUser u){return orders.findTop100ByOrganization_IdAndBranch_IdOrderByCreatedAtDesc(u.organizationId(),u.branchId()).stream().map(OrderService::response).toList();}
 static OrderDtos.OrderResponse response(RestaurantOrder o){return new OrderDtos.OrderResponse(o.getId(),o.getCurrency(),o.getSubtotal(),o.getTax(),o.getTotal(),o.getStatus(),o.getCreatedAt(),o.getLines().stream().map(l->new OrderDtos.LineResponse(l.getMenuItemId(),l.getItemName(),l.getQuantity(),l.getUnitPrice(),l.getLineTotal())).toList());}
}
