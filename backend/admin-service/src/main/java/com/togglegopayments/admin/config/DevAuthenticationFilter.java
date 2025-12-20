package com.togglegopayments.admin.config;

import com.togglegopayments.admin.model.Role;
import com.togglegopayments.admin.model.User;
import com.togglegopayments.admin.repository.UserRepository;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.context.annotation.Profile;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.UUID;

/**
 * Development authentication filter that extracts user info from dev token
 * and sets up SecurityContext for @PreAuthorize to work.
 */
@Component
@Profile("dev")
public class DevAuthenticationFilter extends OncePerRequestFilter {

    private static final Logger logger = LoggerFactory.getLogger(DevAuthenticationFilter.class);

    @Autowired
    private UserRepository userRepository;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {

        // Only process if no authentication exists
        if (SecurityContextHolder.getContext().getAuthentication() == null) {
            String authHeader = request.getHeader("Authorization");

            // Check for dev token format: "Bearer dev-token-{userId}"
            if (authHeader != null && authHeader.startsWith("Bearer dev-token-")) {
                try {
                    // Extract just the UUID part after "Bearer dev-token-"
                    String fullToken = authHeader.substring("Bearer ".length()); // "dev-token-{uuid}"
                    logger.debug("Full token after Bearer: {}", fullToken);
                    String token = fullToken.substring("dev-token-".length()); // "{uuid}"
                    logger.debug("Extracted UUID string: {}", token);
                    UUID userId = UUID.fromString(token);
                    logger.debug("Parsed UUID: {}", userId);

                    // Find user by ID
                    var userOpt = userRepository.findById(userId);
                    logger.debug("User lookup result: {}", userOpt.isPresent() ? "found" : "not found");
                    if (userOpt.isPresent()) {
                        User user = userOpt.get();

                        // Create authorities from user roles
                        List<GrantedAuthority> authorities = new ArrayList<>();
                        Set<Role> roles = user.getRoles();
                        for (Role role : roles) {
                            // Spring Security expects ROLE_ prefix
                            authorities.add(new SimpleGrantedAuthority("ROLE_" + role.name()));
                        }

                        // Create authentication object (automatically authenticated when authorities
                        // are provided)
                        Authentication authentication = new UsernamePasswordAuthenticationToken(
                                user.getEmail(),
                                null,
                                authorities);

                        // Set in SecurityContext
                        SecurityContextHolder.getContext().setAuthentication(authentication);

                        // Set tenant context from user's tenant only if not already set by header
                        if (com.togglegopayments.common.util.TenantContext.getCurrentTenantIdOrNull() == null) {
                            com.togglegopayments.common.util.TenantContext.setTenantId(user.getTenantId());
                            logger.debug("Set default tenant context from user record: {}", user.getTenantId());
                        } else {
                            logger.debug("Tenant context already set to: {}",
                                    com.togglegopayments.common.util.TenantContext.getCurrentTenantId());
                        }

                        logger.debug("Dev authentication set for user: {} with roles: {} and tenant: {}",
                                user.getEmail(), roles, user.getTenantId());
                    }
                } catch (IllegalArgumentException e) {
                    logger.debug("Invalid dev token format: {} - Error: {}", authHeader, e.getMessage());
                } catch (Exception e) {
                    logger.debug("Error processing dev token", e);
                }
            }
        }

        filterChain.doFilter(request, response);
    }
}
