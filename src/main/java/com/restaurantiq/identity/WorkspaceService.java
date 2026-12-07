package com.restaurantiq.identity;
import com.restaurantiq.shared.*;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.Locale;
import java.util.List;
@Service @Transactional
public class WorkspaceService {
 private final UserRepository users;private final BranchRepository branches;private final PasswordEncoder encoder;
 public WorkspaceService(UserRepository users,BranchRepository branches,PasswordEncoder encoder){this.users=users;this.branches=branches;this.encoder=encoder;}
 @Transactional(readOnly=true) public List<WorkspaceDtos.BranchSummary> branches(CurrentUser u){
  requireWorkspaceRole(u);
  return branches.findByOrganization_IdOrderByNameAsc(u.organizationId()).stream()
   .map(b->new WorkspaceDtos.BranchSummary(b.getId(),b.getName(),b.getCurrency())).toList();
 }
 @Transactional(readOnly=true) public List<WorkspaceDtos.StaffSummary> users(CurrentUser u){
  requireWorkspaceRole(u);
  return users.findByOrganization_IdOrderByNameAsc(u.organizationId()).stream()
   .map(x->new WorkspaceDtos.StaffSummary(x.getId(),x.getBranch().getId(),x.getBranch().getName(),x.getName(),x.getEmail(),x.getRole().name(),x.isActive())).toList();
 }
 public WorkspaceDtos.ResourceResponse createBranch(CurrentUser u,WorkspaceDtos.BranchRequest r){
  if(!u.role().equals(Role.OWNER.name()))throw ApiException.forbidden();
  var current=branches.findByIdAndOrganization_Id(u.branchId(),u.organizationId()).orElseThrow(ApiException::forbidden);
  var branch=branches.save(new Branch(current.getOrganization(),r.name().trim(),r.currency()==null?current.getCurrency():r.currency()));
  return new WorkspaceDtos.ResourceResponse(branch.getId(),branch.getName(),null,null,branch.getCurrency());
 }
 public WorkspaceDtos.ResourceResponse createUser(CurrentUser u,WorkspaceDtos.UserRequest r){
  if(!u.role().equals(Role.OWNER.name())&&!u.role().equals(Role.MANAGER.name()))throw ApiException.forbidden();
  if(r.role()==Role.OWNER)throw ApiException.forbidden();
  var branch=branches.findByIdAndOrganization_Id(r.branchId(),u.organizationId()).orElseThrow(()->ApiException.notFound("Branch not found"));
  String email=r.email().trim().toLowerCase(Locale.ROOT);
  if(users.existsByOrganization_IdAndEmail(u.organizationId(),email))throw ApiException.badRequest("A user with this email already exists in the organization");
  var user=users.save(new AppUser(branch.getOrganization(),branch,r.name().trim(),email,encoder.encode(r.password()),r.role()));
  return new WorkspaceDtos.ResourceResponse(user.getId(),user.getName(),user.getEmail(),user.getRole().name(),null);
 }
 private void requireWorkspaceRole(CurrentUser u){
  if(!u.role().equals(Role.OWNER.name())&&!u.role().equals(Role.MANAGER.name()))throw ApiException.forbidden();
 }
}
