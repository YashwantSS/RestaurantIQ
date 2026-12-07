package com.restaurantiq.identity;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.*;
public interface UserRepository extends JpaRepository<AppUser,UUID> {
 Optional<AppUser> findByOrganization_IdAndEmail(UUID organizationId,String email);
 boolean existsByOrganization_IdAndEmail(UUID org,String email);
 List<AppUser> findByOrganization_IdOrderByNameAsc(UUID organizationId);
}
