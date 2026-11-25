package com.easyroute.chapathidelivery.settings.repository;

import com.easyroute.chapathidelivery.settings.domain.BusinessNonDeliveryWeekday;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BusinessNonDeliveryWeekdayRepository extends JpaRepository<BusinessNonDeliveryWeekday, Long> {
    List<BusinessNonDeliveryWeekday> findAllByOrderByIsoDayOfWeekAsc();
    boolean existsByIsoDayOfWeek(int isoDayOfWeek);
    java.util.Optional<BusinessNonDeliveryWeekday> findByIsoDayOfWeek(int isoDayOfWeek);
}
