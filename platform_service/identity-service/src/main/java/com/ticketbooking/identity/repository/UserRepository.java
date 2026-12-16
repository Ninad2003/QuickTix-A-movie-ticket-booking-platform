package com.ticketbooking.identity.repository;

import com.ticketbooking.identity.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.List;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByEmail(String email);

    List<User> findByUserRolesIsEmpty();

    boolean existsByEmail(String email);
}
