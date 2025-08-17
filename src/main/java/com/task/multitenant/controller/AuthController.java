package com.task.multitenant.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.task.multitenant.dto.request.LoginRequest;
import com.task.multitenant.dto.response.AuthResponseDto;
import com.task.multitenant.security.JwtTokenProvider;
import com.task.multitenant.security.UserPrincipal;
import com.task.multitenant.tenant.TenantContext;

@RestController
@RequestMapping("/auth")
public class AuthController {

    @Autowired
    private JwtTokenProvider tokenProvider;

    @Autowired
    private AuthenticationManager authenticationManager;

    @PostMapping("/login")
    public ResponseEntity<AuthResponseDto> authenticateUser(@RequestBody LoginRequest loginRequest) {

        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        loginRequest.getUsername(),
                        loginRequest.getPassword()));
        String currentTenant = TenantContext.getCurrentTenant();
        System.out.println("Current tenant: " + currentTenant);
        
        SecurityContextHolder.getContext().setAuthentication(authentication);
        UserPrincipal userPrincipal = (UserPrincipal) authentication.getPrincipal();

        String jwt = tokenProvider.generateToken(userPrincipal);

        AuthResponseDto res = new AuthResponseDto();
        res.setId(userPrincipal.getId());
        res.setEmail(userPrincipal.getUsername());
        res.setTenantId(userPrincipal.getTenantId());
        res.setRole(userPrincipal.getRole());
        res.setToken(jwt);
        return new ResponseEntity<>(res, HttpStatus.OK);
    }

}
