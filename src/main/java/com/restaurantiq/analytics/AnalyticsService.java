package com.restaurantiq.analytics;
import com.restaurantiq.orders.*;
import com.restaurantiq.payments.*;
import com.restaurantiq.shared.CurrentUser;
import com.restaurantiq.shared.ApiException;
import com.restaurantiq.identity.BranchRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.*;
import java.time.*;
import java.util.*;
@Service
public class AnalyticsService {
 private final OrderRepository orders;private final PaymentRepository payments;private final BranchRepository branches;
 public AnalyticsService(OrderRepository orders,PaymentRepository payments,BranchRepository branches){this.orders=orders;this.payments=payments;this.branches=branches;}
 @Transactional(readOnly=true) public AnalyticsDtos.DailyOverview overview(CurrentUser u,LocalDate date,ZoneId zone){
  Instant start=date.atStartOfDay(zone).toInstant(),end=date.plusDays(1).atStartOfDay(zone).toInstant();
  var paymentRows=payments.findByOrganization_IdAndBranch_IdAndPaidAtGreaterThanEqualAndPaidAtLessThan(u.organizationId(),u.branchId(),start,end);
  BigDecimal gross=paymentRows.stream().map(Payment::getAmount).reduce(BigDecimal.ZERO,BigDecimal::add).setScale(2,RoundingMode.HALF_UP);
  long paidOrders=orders.countByOrganization_IdAndBranch_IdAndStatusAndCreatedAtGreaterThanEqualAndCreatedAtLessThan(u.organizationId(),u.branchId(),OrderStatus.PAID,start,end);
  long orderCount=orders.countByOrganization_IdAndBranch_IdAndCreatedAtGreaterThanEqualAndCreatedAtLessThan(u.organizationId(),u.branchId(),start,end);
  BigDecimal avg=orders.averageTotalByOrganizationAndBranchAndStatusAndCreatedAt(u.organizationId(),u.branchId(),OrderStatus.PAID.name(),start,end).setScale(2,RoundingMode.HALF_UP);
  String currency=branches.findByIdAndOrganization_Id(u.branchId(),u.organizationId()).orElseThrow(ApiException::forbidden).getCurrency();
  return new AnalyticsDtos.DailyOverview(date,u.branchId(),currency,orderCount,paidOrders,paymentRows.size(),gross,avg);
 }
}
