package com.restaurantiq.orders;

import com.restaurantiq.identity.*;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.*;

@Entity @Table(name="orders",indexes={@Index(columnList="branch_id,created_at"),@Index(columnList="organization_id,created_at")})
public class RestaurantOrder {
 @Id @GeneratedValue(strategy=GenerationType.UUID) private UUID id;
 @ManyToOne(fetch=FetchType.LAZY,optional=false) @JoinColumn(name="organization_id",nullable=false) private Organization organization;
 @ManyToOne(fetch=FetchType.LAZY,optional=false) @JoinColumn(name="branch_id",nullable=false) private Branch branch;
 @ManyToOne(fetch=FetchType.LAZY,optional=false) @JoinColumn(name="created_by",nullable=false) private AppUser createdBy;
 @Column(nullable=false,length=3) private String currency;
 @Column(nullable=false,precision=12,scale=2) private BigDecimal subtotal;
 @Column(nullable=false,precision=12,scale=2) private BigDecimal tax;
 @Column(nullable=false,precision=12,scale=2) private BigDecimal total;
 @Enumerated(EnumType.STRING) @Column(nullable=false) private OrderStatus status;
 @Column(nullable=false) private Instant createdAt;
 @OneToMany(mappedBy="order",cascade=CascadeType.ALL,orphanRemoval=true) private List<OrderLine> lines=new ArrayList<>();
 protected RestaurantOrder(){}
 public RestaurantOrder(Organization org,Branch branch,AppUser user,String currency,BigDecimal subtotal,BigDecimal tax,BigDecimal total){this.organization=org;this.branch=branch;createdBy=user;this.currency=currency;this.subtotal=subtotal;this.tax=tax;this.total=total;status=OrderStatus.OPEN;createdAt=Instant.now();}
 public RestaurantOrder(Organization org,Branch branch,AppUser user,String currency,BigDecimal subtotal,BigDecimal tax,BigDecimal total,Instant createdAt){this(org,branch,user,currency,subtotal,tax,total);this.createdAt=createdAt;}
 public void addLine(OrderLine line){lines.add(line);line.setOrder(this);}
 public UUID getId(){return id;} public UUID getBranchId(){return branch.getId();} public String getCurrency(){return currency;} public BigDecimal getSubtotal(){return subtotal;} public BigDecimal getTax(){return tax;} public BigDecimal getTotal(){return total;} public OrderStatus getStatus(){return status;} public Instant getCreatedAt(){return createdAt;} public List<OrderLine> getLines(){return lines;}
 public void markPaid(){status=OrderStatus.PAID;}
}
