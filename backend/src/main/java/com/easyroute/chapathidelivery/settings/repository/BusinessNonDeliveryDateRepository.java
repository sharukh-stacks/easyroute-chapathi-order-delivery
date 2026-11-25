package com.easyroute.chapathidelivery.settings.repository;

import com.easyroute.chapathidelivery.settings.domain.BusinessNonDeliveryDate;
import java.time.LocalDate;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BusinessNonDeliveryDateRepository extends JpaRepository<BusinessNonDeliveryDate, Long> {
    boolean existsByClosedDate(LocalDate closedDate);
    List<BusinessNonDeliveryDate> findByClosedDateBetweenOrderByClosedDateAsc(LocalDate start, LocalDate end);
}
