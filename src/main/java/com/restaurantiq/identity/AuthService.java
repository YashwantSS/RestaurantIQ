package com.restaurantiq.identity;

import com.restaurantiq.shared.ApiException;
import jakarta.transaction.Transactional;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.beans.factory.annotation.Value;
import java.util.Locale;
import java.util.UUID;

@Service
public class AuthService {
 @Value("${app.public-demo:false}") private boolean publicDemo;
 private final UserRepository users;private final OrganizationRepository organizations;private final BranchRepository branches;private final PasswordEncoder encoder;private final JwtService jwt;
 public AuthService(UserRepository users,OrganizationRepository organizations,BranchRepository branches,PasswordEncoder encoder,JwtService jwt){this.users=users;this.organizations=organizations;this.branches=branches;this.encoder=encoder;this.jwt=jwt;}
 @Transactional public AuthDtos.RegisterResponse register(AuthDtos.RegisterRequest r){
  if(publicDemo) throw ApiException.forbidden();
  String email=r.email().trim().toLowerCase(Locale.ROOT);
  String slug=r.organizationName().trim().toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9]+","-").replaceAll("^-|-$","")+"-"+UUID.randomUUID().toString().substring(0,8);
  var org=organizations.save(new Organization(r.organizationName().trim(),slug));
  var branch=branches.save(new Branch(org,r.branchName().trim(),r.currency()==null?"USD":r.currency()));
  var user=users.save(new AppUser(org,branch,r.ownerName().trim(),email,encoder.encode(r.password()),Role.OWNER));
  return new AuthDtos.RegisterResponse(org.getId(),branch.getId(),user.getId(),"Restaurant workspace created");
 }
 @Transactional public AuthDtos.LoginResponse login(AuthDtos.LoginRequest r){
  var user=users.findByOrganization_IdAndEmail(r.organizationId(),r.email().trim().toLowerCase(Locale.ROOT)).filter(AppUser::isActive).orElseThrow(()->new ApiException(org.springframework.http.HttpStatus.UNAUTHORIZED,"Invalid organization, email, or password"));
  if(!encoder.matches(r.password(),user.getPasswordHash()))throw new ApiException(org.springframework.http.HttpStatus.UNAUTHORIZED,"Invalid organization, email, or password");
  return new AuthDtos.LoginResponse(jwt.issue(user),"Bearer",jwt.getExpirationSeconds(),user.getOrganization().getId(),user.getBranch().getId(),user.getRole().name());
 }
}
