package com.easyroute.chapathidelivery.orders.repository;

import com.easyroute.chapathidelivery.orders.domain.OrderItem;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OrderItemRepository extends JpaRepository<OrderItem, Long> { }
