package com.restaurantiq.identity;
import jakarta.validation.constraints.*;
import java.util.UUID;
public final class WorkspaceDtos {
 private WorkspaceDtos(){}
 public record BranchRequest(@NotBlank @Size(max=120) String name,@Pattern(regexp="[A-Z]{3}") String currency){}
 public record UserRequest(@NotNull UUID branchId,@NotBlank @Size(max=120) String name,@Email @NotBlank @Size(max=254) String email,@NotBlank @Size(min=10,max=100) String password,@NotNull Role role){}
 public record ResourceResponse(UUID id,String name,String email,String role,String currency){}
 public record BranchSummary(UUID id,String name,String currency){}
 public record StaffSummary(UUID id,UUID branchId,String branchName,String name,String email,String role,boolean active){}
}
