package com.easyroute.chapathidelivery.orders.repository;

import com.easyroute.chapathidelivery.orders.domain.OrderStatusHistory;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OrderStatusHistoryRepository extends JpaRepository<OrderStatusHistory, Long> { }
