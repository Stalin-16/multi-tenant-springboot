package com.task.multitenant.service;

import org.springframework.security.core.userdetails.UserDetails;

import com.task.multitenant.dto.request.UserRequest;
import com.task.multitenant.entity.User;
import com.task.multitenant.security.UserPrincipal;

public interface IUserService {
   UserDetails loadUserByUsername(String username);

   UserPrincipal loadUserById(Long id);

   User createUser(UserRequest userRequest);

   boolean deleteUser(Long id, String tenantSchema);
}
