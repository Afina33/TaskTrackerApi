package com.example.tasktrackerapi.repository;

import com.example.tasktrackerapi.entity.User;
import com.example.tasktrackerapi.enums.UserRole;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByUsername(String username);
    Optional<User> findByEmail(String email);
    boolean existsByUsername(String username);
    boolean existsByEmail(String email);
    java.util.List<User> findByRole(UserRole role);
    java.util.List<User> findByActive(Boolean active);
    long countByRole(UserRole role);
}
