package com.restaurantiq.identity;

import com.restaurantiq.catalog.*;
import com.restaurantiq.orders.*;
import com.restaurantiq.payments.*;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.UUID;

/** Isolated sample workspace. Public sessions can only read its branch. */
@Service @ConditionalOnProperty(name="app.public-demo", havingValue="true")
public class PublicDemoService {
 private static final String SLUG = "restaurantiq-public-demo";
 private static final String EMAIL = "public-demo@restaurantiq.invalid";
 private final OrganizationRepository organizations;
 private final BranchRepository branches;
 private final UserRepository users;
 private final CategoryRepository categories;
 private final MenuItemRepository items;
 private final OrderRepository orders;
 private final PaymentRepository payments;
 private final PasswordEncoder encoder;
 private final JwtService jwt;

 public PublicDemoService(OrganizationRepository organizations, BranchRepository branches, UserRepository users,
   CategoryRepository categories, MenuItemRepository items, OrderRepository orders, PaymentRepository payments,
   PasswordEncoder encoder, JwtService jwt) {
  this.organizations=organizations; this.branches=branches; this.users=users; this.categories=categories;
  this.items=items; this.orders=orders; this.payments=payments; this.encoder=encoder; this.jwt=jwt;
 }

 @Transactional public void seed() {
  if (organizations.findBySlug(SLUG).isPresent()) return;
  var org=organizations.save(new Organization("The Good Plate", SLUG));
  var branch=branches.save(new Branch(org,"Downtown","USD"));
  var user=users.save(new AppUser(org,branch,"Demo guest",EMAIL,encoder.encode(UUID.randomUUID().toString()+UUID.randomUUID()),Role.CASHIER));
  var mains=categories.save(new MenuCategory(branch,"Mains",1));
  var drinks=categories.save(new MenuCategory(branch,"Drinks",2));
  var desserts=categories.save(new MenuCategory(branch,"Desserts",3));
  var menu=new ArrayList<MenuItem>();
  String[] names={"Margherita Pizza","Grilled Chicken Bowl","Classic Burger","Mango Lassi","Iced Coffee","Chocolate Brownie"};
  String[] prices={"12.50","14.00","11.50","4.00","4.50","5.25"};
  for(int i=0;i<names.length;i++) menu.add(items.save(new MenuItem(i<3?mains:i<5?drinks:desserts,names[i],null,new BigDecimal(prices[i]))));
  Instant now=Instant.now();
  for(int day=0;day<14;day++) for(int n=0;n<4+(day*3)%7;n++) {
   var lines=new ArrayList<OrderLine>(); BigDecimal subtotal=BigDecimal.ZERO;
   for(int k=0;k<2;k++) {
    var item=menu.get((day+n+k*2)%menu.size());
    var line=new OrderLine(item,1+(day+n+k)%3,item.getPrice());
    lines.add(line); subtotal=subtotal.add(line.getLineTotal());
   }
   Instant placed=now.minus(day,ChronoUnit.DAYS).minus(30+n*12,ChronoUnit.MINUTES);
   var order=new RestaurantOrder(org,branch,user,"USD",subtotal,BigDecimal.ZERO,subtotal,placed);
   lines.forEach(order::addLine); if(n%5!=0) order.markPaid(); orders.save(order);
   if(n%5!=0) payments.save(new Payment(org,branch,order,subtotal,PaymentMethod.CARD,null,placed));
  }
 }

 @Transactional(readOnly=true) public AuthDtos.LoginResponse session() {
  var org=organizations.findBySlug(SLUG).orElseThrow();
  var user=users.findByOrganization_IdAndEmail(org.getId(),EMAIL).filter(AppUser::isActive).orElseThrow();
  return new AuthDtos.LoginResponse(jwt.issueDemo(user),"Bearer",1800,org.getId(),user.getBranch().getId(),"DEMO");
 }
}
