package com.restaurantiq.payments;
import com.restaurantiq.orders.*;
import com.restaurantiq.identity.BranchRepository;
import com.restaurantiq.shared.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.util.*;
@Service @Transactional
public class PaymentService {
 private final PaymentRepository payments;private final OrderRepository orders;private final BranchRepository branches;
 public PaymentService(PaymentRepository payments,OrderRepository orders,BranchRepository branches){this.payments=payments;this.orders=orders;this.branches=branches;}
 public PaymentDtos.Response record(CurrentUser u,UUID orderId,PaymentDtos.CreateRequest r){
  var order=orders.findForUpdate(orderId,u.organizationId(),u.branchId()).orElseThrow(()->ApiException.notFound("Order not found"));
  if(order.getStatus()==OrderStatus.CANCELLED)throw ApiException.badRequest("Cancelled orders cannot be paid");
  BigDecimal already=payments.findByOrder_IdAndOrganization_IdAndBranch_Id(orderId,u.organizationId(),u.branchId()).stream().map(Payment::getAmount).reduce(BigDecimal.ZERO,BigDecimal::add);
  if(already.add(r.amount()).compareTo(order.getTotal())>0)throw ApiException.badRequest("Payment exceeds the outstanding order balance");
  var branch=branches.findByIdAndOrganization_Id(u.branchId(),u.organizationId()).orElseThrow(ApiException::forbidden);
  var p=payments.save(new Payment(branch.getOrganization(),branch,order,r.amount(),r.method(),r.reference()));
  if(already.add(r.amount()).compareTo(order.getTotal())==0)order.markPaid();
  return response(p,orderId);
 }
 static PaymentDtos.Response response(Payment p,UUID orderId){return new PaymentDtos.Response(p.getId(),orderId,p.getAmount(),p.getMethod().name(),p.getReference(),p.getPaidAt());}
}
