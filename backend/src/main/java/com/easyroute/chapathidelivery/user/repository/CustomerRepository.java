package com.easyroute.chapathidelivery.user.repository;

import com.easyroute.chapathidelivery.user.domain.Customer;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CustomerRepository extends JpaRepository<Customer, Long> { }
