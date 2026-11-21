package com.restaurantiq.payments;
import com.restaurantiq.identity.*;
import com.restaurantiq.orders.RestaurantOrder;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;
@Entity @Table(name="payments",indexes=@Index(columnList="branch_id,paid_at"))
public class Payment {
 @Id @GeneratedValue(strategy=GenerationType.UUID) private UUID id;
 @ManyToOne(fetch=FetchType.LAZY,optional=false) @JoinColumn(name="organization_id",nullable=false) private Organization organization;
 @ManyToOne(fetch=FetchType.LAZY,optional=false) @JoinColumn(name="branch_id",nullable=false) private Branch branch;
 @ManyToOne(fetch=FetchType.LAZY,optional=false) @JoinColumn(name="order_id",nullable=false) private RestaurantOrder order;
 @Column(nullable=false,precision=12,scale=2) private BigDecimal amount;
 @Enumerated(EnumType.STRING) @Column(nullable=false) private PaymentMethod method;
 @Column(name="reference",length=120) private String reference;
 @Column(name="paid_at",nullable=false) private Instant paidAt;
 protected Payment(){}
 public Payment(Organization organization,Branch branch,RestaurantOrder order,BigDecimal amount,PaymentMethod method,String reference){this.organization=organization;this.branch=branch;this.order=order;this.amount=amount;this.method=method;this.reference=reference;paidAt=Instant.now();}
 public Payment(Organization organization,Branch branch,RestaurantOrder order,BigDecimal amount,PaymentMethod method,String reference,Instant paidAt){this(organization,branch,order,amount,method,reference);this.paidAt=paidAt;}
 public UUID getId(){return id;} public BigDecimal getAmount(){return amount;} public PaymentMethod getMethod(){return method;} public String getReference(){return reference;} public Instant getPaidAt(){return paidAt;}
}
