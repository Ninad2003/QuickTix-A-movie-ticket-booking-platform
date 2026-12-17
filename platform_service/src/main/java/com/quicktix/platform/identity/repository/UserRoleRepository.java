package com.quicktix.platform.identity.repository;

import com.quicktix.platform.identity.entity.UserRole;
import com.quicktix.platform.identity.entity.UserRoleId;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface UserRoleRepository extends JpaRepository<UserRole, UserRoleId> {
}
