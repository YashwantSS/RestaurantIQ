package com.restaurantiq.identity;

import jakarta.persistence.*;
import java.util.UUID;

@Entity @Table(name="branches", indexes=@Index(columnList="organization_id"))
public class Branch {
    @Id @GeneratedValue(strategy=GenerationType.UUID) private UUID id;
    @ManyToOne(fetch=FetchType.LAZY, optional=false) @JoinColumn(name="organization_id", nullable=false) private Organization organization;
    @Column(nullable=false,length=120) private String name;
    @Column(nullable=false, length=3) private String currency;
    protected Branch() { }
    public Branch(Organization organization,String name,String currency) { this.organization=organization; this.name=name; this.currency=currency; }
    public UUID getId(){return id;} public Organization getOrganization(){return organization;} public String getName(){return name;} public String getCurrency(){return currency;}
}
