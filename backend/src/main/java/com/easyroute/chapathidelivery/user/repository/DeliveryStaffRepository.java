package com.easyroute.chapathidelivery.user.repository;

import com.easyroute.chapathidelivery.user.domain.DeliveryStaff;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DeliveryStaffRepository extends JpaRepository<DeliveryStaff, Long> {
    List<DeliveryStaff> findByActiveTrueOrderByUserContactNameAsc();
}
