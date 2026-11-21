package com.restaurantiq.identity;

import jakarta.persistence.*;
import java.util.UUID;

@Entity @Table(name="app_users", uniqueConstraints=@UniqueConstraint(columnNames={"organization_id","email"}))
public class AppUser {
    @Id @GeneratedValue(strategy=GenerationType.UUID) private UUID id;
    @ManyToOne(fetch=FetchType.LAZY,optional=false) @JoinColumn(name="organization_id",nullable=false) private Organization organization;
    @ManyToOne(fetch=FetchType.LAZY,optional=false) @JoinColumn(name="branch_id",nullable=false) private Branch branch;
    @Column(nullable=false,length=120) private String name;
    @Column(nullable=false,length=254) private String email;
    @Column(name="password_hash",nullable=false) private String passwordHash;
    @Enumerated(EnumType.STRING) @Column(nullable=false) private Role role;
    @Column(nullable=false) private boolean active=true;
    protected AppUser() { }
    public AppUser(Organization o,Branch b,String name,String email,String hash,Role role){organization=o;branch=b;this.name=name;this.email=email;passwordHash=hash;this.role=role;}
    public UUID getId(){return id;} public Organization getOrganization(){return organization;} public Branch getBranch(){return branch;} public String getName(){return name;} public String getEmail(){return email;} public String getPasswordHash(){return passwordHash;} public Role getRole(){return role;} public boolean isActive(){return active;}
}
