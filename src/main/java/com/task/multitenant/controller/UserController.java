package com.task.multitenant.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.task.multitenant.dto.request.UserRequest;
import com.task.multitenant.dto.response.CommonResponse;
import com.task.multitenant.entity.User;
import com.task.multitenant.service.IUserService;

@RestController
@RequestMapping("/users")
public class UserController {

    @Autowired
    private IUserService userService;

    @PostMapping("/create")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<CommonResponse> createUser(@RequestBody UserRequest userRequest) {
        CommonResponse res = new CommonResponse();
        try {
            System.out.println("userRequest1: " + userRequest);
            User user = userService.createUser(userRequest);
            res.setStatus(HttpStatus.CREATED.value());
            res.setMessage("User created successfully");
            res.setData(user);
            return new ResponseEntity<>(res, HttpStatus.CREATED);
        } catch (IllegalArgumentException | IllegalStateException ex) {
            res.setStatus(HttpStatus.BAD_REQUEST.value());
            res.setMessage(ex.getMessage());
            res.setData(null);
            return new ResponseEntity<>(res, HttpStatus.BAD_REQUEST);
        }
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<CommonResponse> deleteUser(
            @PathVariable("id") Long userId,
            @RequestHeader("X-Tenant-ID") String tenantId) {

        boolean isDeleted = userService.deleteUser(userId, tenantId);

        CommonResponse response = new CommonResponse();
        response.setStatus(isDeleted ? HttpStatus.OK.value() : HttpStatus.NOT_FOUND.value());
        response.setMessage(isDeleted
                ? "User deleted successfully for tenant: " + tenantId
                : "User not found or could not be deleted");

        return new ResponseEntity<>(response, isDeleted ? HttpStatus.OK : HttpStatus.NOT_FOUND);
    }

    

}
