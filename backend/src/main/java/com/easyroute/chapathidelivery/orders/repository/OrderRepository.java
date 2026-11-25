package com.easyroute.chapathidelivery.orders.repository;

import com.easyroute.chapathidelivery.orders.domain.CustomerOrder;
import com.easyroute.chapathidelivery.orders.domain.OrderStatus;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OrderRepository extends JpaRepository<CustomerOrder, Long> {
    List<CustomerOrder> findByCustomerIdOrderByPlacedAtDesc(Long customerId);
    List<CustomerOrder> findAllByOrderByPlacedAtDesc();
    List<CustomerOrder> findByStatusInOrderByExpectedDeliveryDateAsc(List<OrderStatus> statuses);
}
