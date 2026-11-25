package com.easyroute.chapathidelivery.user.repository;

import com.easyroute.chapathidelivery.user.domain.AccountStatus;
import com.easyroute.chapathidelivery.user.domain.User;
import com.easyroute.chapathidelivery.user.domain.UserRole;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.EntityGraph;

public interface UserRepository extends JpaRepository<User, Long> {
    @EntityGraph(attributePaths = "customer")
    Optional<User> findByEmailIgnoreCase(String email);
    boolean existsByEmailIgnoreCase(String email);
    List<User> findByRoleAndAccountStatusOrderByCreatedAtAsc(UserRole role, AccountStatus status);
    boolean existsByRole(UserRole role);
}
