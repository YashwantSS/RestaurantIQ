package com.restaurantiq.identity;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.*;
public interface BranchRepository extends JpaRepository<Branch,UUID> {
 Optional<Branch> findByIdAndOrganization_Id(UUID id,UUID organizationId);
 List<Branch> findByOrganization_IdOrderByNameAsc(UUID organizationId);
}
