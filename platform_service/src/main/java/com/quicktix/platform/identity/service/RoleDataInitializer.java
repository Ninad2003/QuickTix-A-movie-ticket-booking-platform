package com.quicktix.platform.identity.service;

import com.quicktix.platform.identity.entity.Role;
import com.quicktix.platform.identity.entity.User;
import com.quicktix.platform.identity.entity.UserRole;
import com.quicktix.platform.identity.repository.RoleRepository;
import com.quicktix.platform.identity.repository.UserRepository;
import com.quicktix.platform.identity.repository.UserRoleRepository;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class RoleDataInitializer implements ApplicationRunner {

    private final RoleRepository roleRepository;
    private final UserRepository userRepository;
    private final UserRoleRepository userRoleRepository;

    public RoleDataInitializer(
            RoleRepository roleRepository,
            UserRepository userRepository,
            UserRoleRepository userRoleRepository) {
        this.roleRepository = roleRepository;
        this.userRepository = userRepository;
        this.userRoleRepository = userRoleRepository;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        for (Role.RoleName roleName : Role.RoleName.values()) {
            if (roleRepository.findByRoleName(roleName).isEmpty()) {
                roleRepository.save(new Role(roleName));
            }
        }

        Role defaultRole = roleRepository.findByRoleName(Role.RoleName.USER)
                .orElseThrow(() -> new IllegalStateException("Failed to initialize USER role"));

        for (User user : userRepository.findByUserRolesIsEmpty()) {
            userRoleRepository.save(new UserRole(user, defaultRole));
        }
    }
}
