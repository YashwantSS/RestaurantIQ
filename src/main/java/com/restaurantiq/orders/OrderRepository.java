package com.restaurantiq.orders;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.Instant;
import java.util.*;
public interface OrderRepository extends JpaRepository<RestaurantOrder,UUID>{
 @org.springframework.data.jpa.repository.Lock(jakarta.persistence.LockModeType.PESSIMISTIC_WRITE)
 @org.springframework.data.jpa.repository.Query("select o from RestaurantOrder o where o.id=:id and o.organization.id=:org and o.branch.id=:branch")
 Optional<RestaurantOrder> findForUpdate(@org.springframework.data.repository.query.Param("id") UUID id,@org.springframework.data.repository.query.Param("org") UUID org,@org.springframework.data.repository.query.Param("branch") UUID branch);
 Optional<RestaurantOrder> findByIdAndOrganization_IdAndBranch_Id(UUID id,UUID org,UUID branch);
 List<RestaurantOrder> findTop100ByOrganization_IdAndBranch_IdOrderByCreatedAtDesc(UUID org,UUID branch);
 List<RestaurantOrder> findByOrganization_IdAndBranch_IdAndCreatedBy_IdOrderByCreatedAtDesc(UUID org,UUID branch,UUID createdBy);
 long countByOrganization_IdAndBranch_IdAndCreatedAtGreaterThanEqualAndCreatedAtLessThan(UUID org,UUID branch,Instant start,Instant end);
 long countByOrganization_IdAndBranch_IdAndStatusAndCreatedAtGreaterThanEqualAndCreatedAtLessThan(UUID org,UUID branch,OrderStatus status,Instant start,Instant end);
 @org.springframework.data.jpa.repository.Query(value="select coalesce(avg(total), 0::numeric) from orders where organization_id=:org and branch_id=:branch and status=:status and created_at>=:start and created_at<:end",nativeQuery=true)
 java.math.BigDecimal averageTotalByOrganizationAndBranchAndStatusAndCreatedAt(@org.springframework.data.repository.query.Param("org") UUID org,@org.springframework.data.repository.query.Param("branch") UUID branch,@org.springframework.data.repository.query.Param("status") String status,@org.springframework.data.repository.query.Param("start") Instant start,@org.springframework.data.repository.query.Param("end") Instant end);
}
