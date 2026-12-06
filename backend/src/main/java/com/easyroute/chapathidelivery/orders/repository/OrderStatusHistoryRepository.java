package com.easyroute.chapathidelivery.orders.repository;

import com.easyroute.chapathidelivery.orders.domain.OrderStatus;
import com.easyroute.chapathidelivery.orders.domain.OrderStatusHistory;
import java.time.Instant;
import java.util.Set;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface OrderStatusHistoryRepository extends JpaRepository<OrderStatusHistory, Long> {
    /** Ids of orders that were moved to the given status before the given time. */
    @Query("select h.order.id from OrderStatusHistory h where h.newStatus = :status and h.changedAt < :before")
    Set<Long> findOrderIdsChangedToStatusBefore(@Param("status") OrderStatus status, @Param("before") Instant before);
}
