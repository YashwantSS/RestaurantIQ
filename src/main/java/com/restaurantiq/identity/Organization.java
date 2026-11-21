package com.restaurantiq.identity;

import jakarta.persistence.*;
import java.util.UUID;

@Entity @Table(name="organizations")
public class Organization {
    @Id @GeneratedValue(strategy=GenerationType.UUID) private UUID id;
    @Column(nullable=false,length=160) private String name;
    @Column(nullable=false, unique=true,length=180) private String slug;
    protected Organization() { }
    public Organization(String name, String slug) { this.name=name; this.slug=slug; }
    public UUID getId() { return id; } public String getName() { return name; }
}
