package com.task.multitenant.config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import com.task.multitenant.entity.Role;
import com.task.multitenant.entity.Tenant;
import com.task.multitenant.entity.User;
import com.task.multitenant.repository.TenantRepository;
import com.task.multitenant.repository.UserRepository;

@Component
public class SuperUserInitializer implements ApplicationRunner {

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private TenantRepository tenantRepository;

    @Override
    public void run(ApplicationArguments args) {
        if (!userRepository.existsByUsername("superadmin")) {
            Tenant tenant = new Tenant();
            tenant.setName("superadmin");
            tenant.setSchemaName("public");
            tenantRepository.save(tenant);
            User superUser = new User();
            superUser.setUsername("superadmin");
            superUser.setPassword(passwordEncoder.encode("admin"));
            superUser.setTenantId(tenant.getName());
            superUser.setRole(Role.SUPER_ADMIN);
            userRepository.save(superUser);
            System.out.println("Super user created");
        }
    }
}
