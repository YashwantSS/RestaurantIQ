package com.restaurantiq.identity;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.UUID;
public interface OrganizationRepository extends JpaRepository<Organization,UUID> {
 java.util.Optional<Organization> findBySlug(String slug);
}
