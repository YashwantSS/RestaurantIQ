package com.restaurantiq.orders;

import com.restaurantiq.catalog.MenuItem;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.util.UUID;

@Entity @Table(name="order_lines")
public class OrderLine {
 @Id @GeneratedValue(strategy=GenerationType.UUID) private UUID id;
 @ManyToOne(fetch=FetchType.LAZY,optional=false) @JoinColumn(name="order_id",nullable=false) private RestaurantOrder order;
 @ManyToOne(fetch=FetchType.LAZY,optional=false) @JoinColumn(name="menu_item_id",nullable=false) private MenuItem menuItem;
 @Column(nullable=false,length=120) private String itemName;
 @Column(nullable=false) private int quantity;
 @Column(nullable=false,precision=12,scale=2) private BigDecimal unitPrice;
 @Column(nullable=false,precision=12,scale=2) private BigDecimal lineTotal;
 protected OrderLine(){}
 public OrderLine(MenuItem item,int quantity,BigDecimal unitPrice){menuItem=item;itemName=item.getName();this.quantity=quantity;this.unitPrice=unitPrice;lineTotal=unitPrice.multiply(BigDecimal.valueOf(quantity));}
 void setOrder(RestaurantOrder o){order=o;}
 public UUID getId(){return id;} public UUID getMenuItemId(){return menuItem.getId();} public String getItemName(){return itemName;} public int getQuantity(){return quantity;} public BigDecimal getUnitPrice(){return unitPrice;} public BigDecimal getLineTotal(){return lineTotal;}
}
