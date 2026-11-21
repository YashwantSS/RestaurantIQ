package com.restaurantiq.catalog;

import com.restaurantiq.identity.Branch;
import jakarta.persistence.*;
import java.util.UUID;

@Entity @Table(name="menu_categories",uniqueConstraints=@UniqueConstraint(columnNames={"branch_id","name"}))
public class MenuCategory {
    @Id @GeneratedValue(strategy=GenerationType.UUID) private UUID id;
    @ManyToOne(fetch=FetchType.LAZY,optional=false) @JoinColumn(name="branch_id",nullable=false) private Branch branch;
    @Column(nullable=false,length=100) private String name;
    @Column(name="sort_order",nullable=false) private int sortOrder;
    @Column(nullable=false) private boolean active=true;
    protected MenuCategory(){ }
    public MenuCategory(Branch branch,String name,int sortOrder){this.branch=branch;this.name=name;this.sortOrder=sortOrder;}
    public UUID getId(){return id;} public Branch getBranch(){return branch;} public String getName(){return name;} public int getSortOrder(){return sortOrder;} public boolean isActive(){return active;}
}
