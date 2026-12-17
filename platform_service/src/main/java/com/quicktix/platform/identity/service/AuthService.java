package com.quicktix.platform.identity.service;

import com.quicktix.platform.identity.dto.*;
import com.quicktix.platform.identity.entity.*;
import com.quicktix.platform.identity.exception.InvalidCredentialsException;
import com.quicktix.platform.identity.exception.RoleNotFoundException;
import com.quicktix.platform.identity.exception.UserAlreadyExistsException;
import com.quicktix.platform.identity.exception.UserNotFoundException;
import com.quicktix.platform.identity.repository.*;
import com.quicktix.platform.identity.security.JwtUtil;
import io.jsonwebtoken.JwtException;
import org.springframework.security.authentication.*;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final UserRoleRepository userRoleRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;
    private final AuthenticationManager authenticationManager;

    public AuthService(UserRepository userRepository,
            RoleRepository roleRepository,
            UserRoleRepository userRoleRepository,
            PasswordEncoder passwordEncoder,
            JwtUtil jwtUtil,
            AuthenticationManager authenticationManager) {

        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.userRoleRepository = userRoleRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtUtil = jwtUtil;
        this.authenticationManager = authenticationManager;
    }

    @Transactional
    public void register(RegisterRequest request) {

        if (userRepository.existsByEmail(request.getEmail())) {
            throw new UserAlreadyExistsException("Email already exists");
        }

        // Look up the default role before persisting the user so missing seed data
        // cannot leave an account without a matching user_roles row.
        Role.RoleName roleName = Role.RoleName.USER;
        Role role = roleRepository.findByRoleName(roleName)
                .orElseThrow(() -> new RoleNotFoundException("Role not found: " + roleName));

        User user = new User(
                request.getName(),
                request.getEmail(),
                passwordEncoder.encode(request.getPassword()),
                request.getPhone());

        user = userRepository.save(user);

        UserRole userRole = new UserRole();
        userRole.setUser(user);
        userRole.setRole(role);
        userRole.setId(new UserRoleId(user.getId(), role.getId()));

        userRoleRepository.save(userRole);
    }

    @Transactional(readOnly = true)
    public AuthResponse login(LoginRequest request) {

        try {
            authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            request.getEmail(),
                            request.getPassword()));
        } catch (DisabledException e) {
            throw new InvalidCredentialsException("Account is blocked");
        } catch (BadCredentialsException e) {
            throw new InvalidCredentialsException("Invalid email or password");
        }

        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new UserNotFoundException("User not found"));

        List<String> roles = new ArrayList<>();
        user.getUserRoles().forEach(ur -> roles.add(ur.getRole().getRoleName().name()));

        Map<String, Object> claims = new HashMap<>();
        claims.put("roles", roles);
        claims.put("userId", user.getId());

        String token = jwtUtil.generateToken(user.getEmail(), claims);

        return new AuthResponse(token, user.getId(), roles);
    }

    @Transactional(readOnly = true)
    public TokenValidationResponse validateToken(String token) {

        final String email;
        try {
            var claims = jwtUtil.extractAllClaims(token);
            if (jwtUtil.isTokenExpired(claims)) {
                throw new InvalidCredentialsException("Token has expired");
            }
            email = claims.getSubject();
        } catch (JwtException | IllegalArgumentException e) {
            throw new InvalidCredentialsException("Invalid token");
        }

        if (email == null || email.isBlank()) {
            throw new InvalidCredentialsException("Invalid token");
        }

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new UserNotFoundException("User not found"));

        if (user.getStatus() != User.Status.ACTIVE) {
            throw new InvalidCredentialsException("Account is blocked");
        }

        List<String> roles = new ArrayList<>();
        user.getUserRoles().forEach(ur -> roles.add(ur.getRole().getRoleName().name()));

        return new TokenValidationResponse(
                user.getId(),
                user.getEmail(),
                roles,
                true);
    }

    @Transactional
    public void addRoleToUser(Long userId, String roleName) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new UserNotFoundException("User not found"));

        final Role.RoleName roleEnum;
        try {
            roleEnum = Role.RoleName.valueOf(roleName.trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException | NullPointerException e) {
            throw new RoleNotFoundException("Role not found: " + roleName);
        }

        Role role = roleRepository.findByRoleName(roleEnum)
                .orElseThrow(() -> new RoleNotFoundException("Role not found"));

        boolean alreadyHasRole = user.getUserRoles().stream()
                .anyMatch(ur -> ur.getRole().getRoleName() == roleEnum);

        if (alreadyHasRole) {
            return; // Idempotent
        }

        UserRole userRole = new UserRole();
        userRole.setUser(user);
        userRole.setRole(role);
        userRole.setId(new UserRoleId(user.getId(), role.getId()));

        userRoleRepository.save(userRole);
    }

    /**
     * Get user info by ID.
     * 
     * @param userId User ID
     * @return UserInfoResponse with name and email
     */
    @Transactional(readOnly = true)
    public UserInfoResponse getUserById(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new UserNotFoundException("User not found: " + userId));
        return new UserInfoResponse(user.getId(), user.getName(), user.getEmail());
    }
}
