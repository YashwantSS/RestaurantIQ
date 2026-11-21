package com.restaurantiq.identity;
import com.restaurantiq.shared.CurrentUser;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
@RestController @RequestMapping("/api/v1/workspace")
public class WorkspaceController {
 private final WorkspaceService service;public WorkspaceController(WorkspaceService service){this.service=service;}
 @PostMapping("/branches") WorkspaceDtos.ResourceResponse branch(@AuthenticationPrincipal CurrentUser u,@Valid @RequestBody WorkspaceDtos.BranchRequest r){return service.createBranch(u,r);}
 @PostMapping("/users") WorkspaceDtos.ResourceResponse user(@AuthenticationPrincipal CurrentUser u,@Valid @RequestBody WorkspaceDtos.UserRequest r){return service.createUser(u,r);}
}
