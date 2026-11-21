package com.restaurantiq.catalog;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.*;
public interface CategoryRepository extends JpaRepository<MenuCategory,UUID>{List<MenuCategory> findByBranch_IdAndBranch_Organization_IdOrderBySortOrder(UUID branchId,UUID organizationId);Optional<MenuCategory> findByIdAndBranch_IdAndBranch_Organization_Id(UUID id,UUID branchId,UUID organizationId);}
