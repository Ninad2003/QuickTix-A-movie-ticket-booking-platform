package com.ticketbooking.identity.service;

import com.ticketbooking.identity.entity.Role;
import com.ticketbooking.identity.entity.User;
import com.ticketbooking.identity.entity.UserRole;
import com.ticketbooking.identity.repository.RoleRepository;
import com.ticketbooking.identity.repository.UserRepository;
import com.ticketbooking.identity.repository.UserRoleRepository;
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
