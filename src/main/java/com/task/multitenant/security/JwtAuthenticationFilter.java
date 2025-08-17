package com.task.multitenant.security;

import java.io.IOException;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.web.filter.OncePerRequestFilter;

import com.mysql.cj.util.StringUtils;
import com.task.multitenant.entity.Tenant;
import com.task.multitenant.repository.TenantRepository;
import com.task.multitenant.service.IUserService;
import com.task.multitenant.tenant.TenantContext;

import jakarta.persistence.EntityNotFoundException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

//Filter for authentication
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    @Autowired
    private JwtTokenProvider tokenProvider;

    @Autowired
    private IUserService userService;
    @Autowired
    private TenantRepository tenantRepository;

    @Override
    protected void doFilterInternal(HttpServletRequest request,
            HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
        try {
            String jwt = getJwtFromRequest(request);
            String tenantId = request.getHeader("X-Tenant-ID");

            // FIRST look up tenant in default schema
            Tenant tenant = tenantRepository.findByName(tenantId)
                    .orElseThrow(() -> new EntityNotFoundException("Tenant not found with id: " + tenantId));

            // THEN switch to tenant schema
            TenantContext.setCurrentTenant(tenant.getSchemaName());
            System.out.println("Current tenant: " + TenantContext.getCurrentTenant());

            if (StringUtils.isNullOrEmpty(jwt)) {
                filterChain.doFilter(request, response);
                return;
            }

            if (tokenProvider.validateToken(jwt)) {
                Long userId = tokenProvider.getUserIdFromJWT(jwt);
                UserPrincipal userPrincipal = userService.loadUserById(userId);
                UsernamePasswordAuthenticationToken authentication = new UsernamePasswordAuthenticationToken(
                        userPrincipal, null, userPrincipal.getAuthorities());
                authentication.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                SecurityContextHolder.getContext().setAuthentication(authentication);
            }
        } catch (Exception ex) {
            logger.error("Could not set user authentication in security context", ex);
            response.sendError(HttpServletResponse.SC_FORBIDDEN, "Invalid tenant or authentication");
            return;
        }

        filterChain.doFilter(request, response);
    }

    private String getJwtFromRequest(HttpServletRequest request) {
        String bearerToken = request.getHeader("Authorization");
        if (!StringUtils.isNullOrEmpty(bearerToken) && bearerToken.startsWith("Bearer ")) {
            return bearerToken.substring(7);
        }
        return null;
    }
}
