package com.restaurantiq.catalog;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.util.UUID;

@Entity @Table(name="menu_items",uniqueConstraints=@UniqueConstraint(columnNames={"category_id","name"}))
public class MenuItem {
    @Id @GeneratedValue(strategy=GenerationType.UUID) private UUID id;
    @ManyToOne(fetch=FetchType.LAZY,optional=false) @JoinColumn(name="category_id",nullable=false) private MenuCategory category;
    @Column(nullable=false,length=120) private String name;
    @Column(length=500) private String description;
    @Column(nullable=false,precision=12,scale=2) private BigDecimal price;
    @Column(nullable=false) private boolean available=true;
    protected MenuItem(){ }
    public MenuItem(MenuCategory category,String name,String description,BigDecimal price){this.category=category;this.name=name;this.description=description;this.price=price;}
    public void update(MenuCategory category,String name,String description,BigDecimal price,boolean available){this.category=category;this.name=name;this.description=description;this.price=price;this.available=available;}
    public void archive(){this.available=false;}
    public UUID getId(){return id;} public MenuCategory getCategory(){return category;} public String getName(){return name;} public String getDescription(){return description;} public BigDecimal getPrice(){return price;} public boolean isAvailable(){return available;}
}
