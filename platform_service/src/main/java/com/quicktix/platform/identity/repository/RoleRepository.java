package com.quicktix.platform.identity.repository;

import com.quicktix.platform.identity.entity.Role;
import com.quicktix.platform.identity.entity.Role.RoleName;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface RoleRepository extends JpaRepository<Role, Integer> {

    Optional<Role> findByRoleName(RoleName roleName);
}
