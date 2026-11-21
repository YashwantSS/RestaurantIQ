package com.restaurantiq.payments;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.Instant;
import java.util.*;
public interface PaymentRepository extends JpaRepository<Payment,UUID>{List<Payment> findByOrder_IdAndOrganization_IdAndBranch_Id(UUID orderId,UUID org,UUID branch);List<Payment> findByOrganization_IdAndBranch_IdAndPaidAtGreaterThanEqualAndPaidAtLessThan(UUID org,UUID branch,Instant start,Instant end);}
