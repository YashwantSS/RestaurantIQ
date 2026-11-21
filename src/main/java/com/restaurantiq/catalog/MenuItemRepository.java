package com.restaurantiq.catalog;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.*;
public interface MenuItemRepository extends JpaRepository<MenuItem,UUID>{List<MenuItem> findByCategory_Branch_IdAndCategory_Branch_Organization_Id(UUID branchId,UUID organizationId);Optional<MenuItem> findByIdAndCategory_Branch_IdAndCategory_Branch_Organization_Id(UUID id,UUID branchId,UUID organizationId);}
