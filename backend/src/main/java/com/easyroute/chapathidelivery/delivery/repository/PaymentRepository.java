package com.easyroute.chapathidelivery.delivery.repository;

import com.easyroute.chapathidelivery.delivery.domain.Payment;
import java.math.BigDecimal;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface PaymentRepository extends JpaRepository<Payment, Long> {
    List<Payment> findByOrderIdOrderByCollectedAtAsc(Long orderId);
    @Query("select coalesce(sum(p.amount), 0) from Payment p where p.order.id = :orderId and p.status = com.easyroute.chapathidelivery.delivery.domain.PaymentStatus.COLLECTED")
    BigDecimal sumCollectedForOrder(@Param("orderId") Long orderId);
}
