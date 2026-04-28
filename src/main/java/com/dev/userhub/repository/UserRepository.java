package com.dev.userhub.repository;

import com.dev.userhub.entity.User;
import com.dev.userhub.enums.Role;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByUsername(String username);

    Optional<User> findByEmail(String email);

    boolean existsByUsername(String username);

    boolean existsByEmail(String email);

    List<User> findAllByRole(Role role);

    long countByCreatedAtAfter(LocalDateTime date);

    long countByRole(Role role);

    long countByRoleAndCreatedAtAfter(Role role, LocalDateTime date);
}
