package com.restaurantiq.shared;
import com.restaurantiq.catalog.*;
import com.restaurantiq.identity.*;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.util.UUID;
@Configuration
public class DemoData {
 @Bean @ConditionalOnProperty(name="app.demo-data",havingValue="true") ApplicationRunner demoRunner(OrganizationRepository organizations,BranchRepository branches,UserRepository users,CategoryRepository categories,MenuItemRepository items,PasswordEncoder encoder){
  return args->{if(organizations.count()>0)return; seed(organizations,branches,users,categories,items,encoder);};
 }
 @Transactional void seed(OrganizationRepository organizations,BranchRepository branches,UserRepository users,CategoryRepository categories,MenuItemRepository items,PasswordEncoder encoder){
  var org=organizations.save(new Organization("Demo Restaurant","demo-"+UUID.randomUUID().toString().substring(0,8)));
  var branch=branches.save(new Branch(org,"Main Branch","USD"));
  users.save(new AppUser(org,branch,"Demo Owner","owner@demo.restaurantiq.local",encoder.encode("ChangeMe123!"),Role.OWNER));
  var mains=categories.save(new MenuCategory(branch,"Main Course",1));var drinks=categories.save(new MenuCategory(branch,"Drinks",2));
  items.save(new MenuItem(mains,"Classic Burger","Beef patty, lettuce, tomato",new BigDecimal("12.50")));
  items.save(new MenuItem(mains,"Garden Salad","Seasonal greens",new BigDecimal("9.00")));
  items.save(new MenuItem(drinks,"Iced Tea","Fresh brewed",new BigDecimal("3.50")));
 }
}
