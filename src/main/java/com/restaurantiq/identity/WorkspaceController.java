package com.restaurantiq.identity;
import com.restaurantiq.shared.CurrentUser;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import java.util.List;
@RestController @RequestMapping("/api/v1/workspace")
public class WorkspaceController {
 private final WorkspaceService service;public WorkspaceController(WorkspaceService service){this.service=service;}
 @GetMapping("/branches") @PreAuthorize("hasAnyRole('OWNER','MANAGER')") List<WorkspaceDtos.BranchSummary> branches(@AuthenticationPrincipal CurrentUser u){return service.branches(u);}
 @GetMapping("/users") @PreAuthorize("hasAnyRole('OWNER','MANAGER')") List<WorkspaceDtos.StaffSummary> users(@AuthenticationPrincipal CurrentUser u){return service.users(u);}
 @PostMapping("/branches") @PreAuthorize("hasRole('OWNER')") WorkspaceDtos.ResourceResponse branch(@AuthenticationPrincipal CurrentUser u,@Valid @RequestBody WorkspaceDtos.BranchRequest r){return service.createBranch(u,r);}
 @PostMapping("/users") @PreAuthorize("hasAnyRole('OWNER','MANAGER')") WorkspaceDtos.ResourceResponse user(@AuthenticationPrincipal CurrentUser u,@Valid @RequestBody WorkspaceDtos.UserRequest r){return service.createUser(u,r);}
}
