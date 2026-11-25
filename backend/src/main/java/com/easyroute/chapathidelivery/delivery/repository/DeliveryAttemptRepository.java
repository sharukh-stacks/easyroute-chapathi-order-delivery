package com.easyroute.chapathidelivery.delivery.repository;

import com.easyroute.chapathidelivery.delivery.domain.DeliveryAttempt;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DeliveryAttemptRepository extends JpaRepository<DeliveryAttempt, Long> {
    long countByDeliveryId(Long deliveryId);
}
