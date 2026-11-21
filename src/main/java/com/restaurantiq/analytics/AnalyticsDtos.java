package com.restaurantiq.analytics;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;
public final class AnalyticsDtos {
 private AnalyticsDtos(){}
 public record DailyOverview(LocalDate date,UUID branchId,String currency,long orderCount,long paidOrderCount,long paymentCount,BigDecimal grossSales,BigDecimal averagePaidOrderValue){}
}
