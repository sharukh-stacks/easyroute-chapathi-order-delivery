package com.easyroute.chapathidelivery.delivery.repository;

import com.easyroute.chapathidelivery.delivery.domain.Delivery;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DeliveryRepository extends JpaRepository<Delivery, Long> {
    Optional<Delivery> findByOrderId(Long orderId);
    List<Delivery> findByAssignedStaffUserIdOrderByAssignedAtAsc(Long userId);
}
